package com.example.agtmod.agent;

import com.sun.tools.attach.VirtualMachine;

import java.io.File;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import sun.misc.Unsafe;

public final class AgentAttacher {

    private static final String AGENT_RESOURCE = "/assets/agtmod/agent/agtmod-health-agent.jar";
    private static final String AGENT_FILE_NAME = "agtmod-health-agent.jar";
    private static boolean attached = false;

    private AgentAttacher() {}

    public static synchronized void attach() {
        if (attached) return;
        attached = true;

        try {
            System.out.println("[AgentAttacher] === 开始加载 HealthRedirectAgent ===");

            Path agentPath = extractAgentJar();
            if (agentPath == null || !Files.exists(agentPath)) {
                System.err.println("[AgentAttacher] Agent JAR 文件不存在");
                return;
            }

            if (isAgentAlreadyLoaded()) {
                System.out.println("[AgentAttacher] Agent 已通过 -javaagent 加载，跳过自附加");
                return;
            }

            attachAgent(agentPath);
        } catch (Exception e) {
            System.err.println("[AgentAttacher] 加载失败:");
            e.printStackTrace();
        }
    }

    private static boolean isAgentAlreadyLoaded() {
        try {
            Class<?> cls = Class.forName("com.example.agtmod.agent.HealthRedirectAgent");
            Field f = cls.getField("instrumentation");
            return f.get(null) != null;
        } catch (Exception e) {
            return false;
        }
    }

    private static void attachAgent(Path agentPath) {
        try {
            String pid = getCurrentPid();
            System.out.println("[AgentAttacher] 附加 Agent 到 PID: " + pid);

            enableSelfAttach();

            VirtualMachine vm = VirtualMachine.attach(pid);
            try {
                vm.loadAgent(agentPath.toString());
                System.out.println("[AgentAttacher] Agent 附加成功");
            } finally {
                vm.detach();
            }
        } catch (Exception e) {
            System.err.println("[AgentAttacher] Agent 附加失败: " + e.getMessage());
            trySubprocessAttach(agentPath);
        }
    }

    private static void enableSelfAttach() {
        try {
            Class<?> hotSpotVMClass = Class.forName("sun.tools.attach.HotSpotVirtualMachine");
            Field allowAttachSelfField = hotSpotVMClass.getDeclaredField("ALLOW_ATTACH_SELF");
            Unsafe unsafe = getUnsafe();
            Object staticFieldBase = unsafe.staticFieldBase(allowAttachSelfField);
            long staticFieldOffset = unsafe.staticFieldOffset(allowAttachSelfField);
            unsafe.putBoolean(staticFieldBase, staticFieldOffset, true);
            System.out.println("[AgentAttacher] 已启用自我附加");
        } catch (Exception e) {
            System.err.println("[AgentAttacher] 启用自我附加失败: " + e.getMessage());
        }
    }

    private static Unsafe getUnsafe() throws Exception {
        Field field = Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return (Unsafe) field.get(null);
    }

    private static void trySubprocessAttach(Path agentPath) {
        try {
            System.out.println("[AgentAttacher] 尝试子进程附加...");

            String pidStr = getCurrentPid();
            String javaHome = System.getProperty("java.home");
            File javaExe = new File(javaHome, "bin/java.exe");
            if (!javaExe.exists()) {
                javaExe = new File(javaHome, "bin/java");
            }
            if (!javaExe.exists()) return;

            ProcessBuilder pb = new ProcessBuilder(
                    javaExe.getAbsolutePath(),
                    "-cp", agentPath.toString(),
                    "com.example.agtmod.agent.SubAttachAgent",
                    pidStr,
                    agentPath.toString()
            );
            pb.redirectErrorStream(true);

            Process proc = pb.start();
            try (InputStream out = proc.getInputStream()) {
                byte[] buf = new byte[4096];
                int len;
                while ((len = out.read(buf)) != -1) {
                    System.out.write(buf, 0, len);
                }
            }

            int exitCode = proc.waitFor();
            if (exitCode == 0) {
                System.out.println("[AgentAttacher] 子进程附加成功");
            } else {
                System.err.println("[AgentAttacher] 子进程退出码: " + exitCode);
                printManualGuide(agentPath);
            }
        } catch (Exception e) {
            System.err.println("[AgentAttacher] 子进程附加失败: " + e.getMessage());
            printManualGuide(agentPath);
        }
    }

    private static void printManualGuide(Path agentPath) {
        System.err.println("[AgentAttacher] ============================================");
        System.err.println("[AgentAttacher] 自动附加均失败，请在 JVM 参数中添加：");
        System.err.println("[AgentAttacher]   --add-exports jdk.attach/sun.tools.attach=ALL-UNNAMED");
        System.err.println("[AgentAttacher]   -javaagent:\"" + agentPath + "\"");
        System.err.println("[AgentAttacher] ============================================");
    }

    private static Path extractAgentJar() throws Exception {
        Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"), "agtmod-agent");
        Files.createDirectories(tempDir);
        Path outputPath = tempDir.resolve(AGENT_FILE_NAME);

        InputStream in = AgentAttacher.class.getResourceAsStream(AGENT_RESOURCE);
        if (in == null) in = ClassLoader.getSystemClassLoader().getResourceAsStream("assets/agtmod/agent/" + AGENT_FILE_NAME);
        if (in == null) in = Thread.currentThread().getContextClassLoader().getResourceAsStream("assets/agtmod/agent/" + AGENT_FILE_NAME);

        if (in == null) {
            throw new Exception("未找到资源: " + AGENT_RESOURCE);
        }

        try {
            Files.copy(in, outputPath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[AgentAttacher] Agent 已提取到: " + outputPath);
        } finally {
            in.close();
        }
        return outputPath;
    }

    private static String getCurrentPid() {
        return ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
    }
}