package com.example.agtmod.temp;

import com.erchien.arcanevortex.Agent.AgentLoad;
import com.sun.tools.attach.VirtualMachine;
import sun.misc.Unsafe;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.file.*;
import java.util.Enumeration;

public class agent {
    //
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.erchien.arcanevortex.Agent;

import com.sun.tools.attach.VirtualMachine;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import sun.misc.Unsafe;

    public class AgentLoad {
        public AgentLoad() {
        }

        public static void loadAgent() {
            try {
                System.out.println("[ArcaneVortex] 开始加载Agent...");
                Path agentPath = extractAgentJar();
                if (agentPath != null && Files.exists(agentPath, new LinkOption[0])) {
                    attachAgent(agentPath);
                } else {
                    System.err.println("[ArcaneVortex] Agent JAR文件不存在");
                }
            } catch (Exception var1) {
                Exception e = var1;
                System.err.println("[ArcaneVortex] Agent加载失败: " + e.getMessage());
                e.printStackTrace();
            }

        }

        private static Path extractAgentJar() throws IOException {
            String agentFileName = "arcanevortex-agent.jar";
            String resourcePath = "assets/arcanevortex/agent/" + agentFileName;
            Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"), "arcanevortex");
            if (!Files.exists(tempDir, new LinkOption[0])) {
                Files.createDirectories(tempDir);
            }

            Path outputPath = tempDir.resolve(agentFileName);
            InputStream in = null;
            in = com.erchien.arcanevortex.Agent.AgentLoad.class.getClassLoader().getResourceAsStream(resourcePath);
            if (in == null) {
                in = ClassLoader.getSystemClassLoader().getResourceAsStream(resourcePath);
            }

            if (in == null) {
                in = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath);
            }

            Path devPath;
            if (in == null) {
                devPath = Paths.get("src/main/resources", resourcePath);
                if (Files.exists(devPath, new LinkOption[0])) {
                    Files.copy(devPath, outputPath, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("[ArcaneVortex] Agent已从开发环境提取到: " + outputPath);
                    return outputPath;
                }
            }

            if (in != null) {
                try {
                    Files.copy(in, outputPath, new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
                    System.out.println("[ArcaneVortex] Agent已提取到: " + outputPath);
                    devPath = outputPath;
                } finally {
                    in.close();
                }

                return devPath;
            } else {
                System.err.println("[ArcaneVortex] 可用的资源:");

                try {
                    Enumeration<URL> resources = com.erchien.arcanevortex.Agent.AgentLoad.class.getClassLoader().getResources("assets");

                    while(resources.hasMoreElements()) {
                        System.err.println("资源: " + resources.nextElement());
                    }
                } catch (Exception var10) {
                    Exception e = var10;
                    System.err.println("列出资源时出错: " + e.getMessage());
                }

                throw new FileNotFoundException("Agent JAR未找到: " + resourcePath);
            }
        }

        private static void attachAgent(Path agentPath) {
            try {
                String pid = getCurrentPid();
                System.out.println("[ArcaneVortex] 附加Agent到PID: " + pid);
                enableSelfAttach();
                VirtualMachine vm = VirtualMachine.attach(pid);
                vm.loadAgent(agentPath.toString());
                vm.detach();
                System.out.println("[ArcaneVortex] Agent附加成功");
            } catch (Exception var3) {
                Exception e = var3;
                System.err.println("[ArcaneVortex] Agent附加失败: " + e.getMessage());
                tryAlternativeAttach(agentPath);
            }

        }

        private static void enableSelfAttach() {
            try {
                Class<?> hotSpotVMClass = Class.forName("sun.tools.attach.HotSpotVirtualMachine");
                Field allowAttachSelfField = hotSpotVMClass.getDeclaredField("ALLOW_ATTACH_SELF");
                Unsafe unsafe = getUnsafe();
                Field baseField = Unsafe.class.getDeclaredField("theUnsafe");
                baseField.setAccessible(true);
                unsafe = (Unsafe)baseField.get((Object)null);
                Object staticFieldBase = unsafe.staticFieldBase(allowAttachSelfField);
                long staticFieldOffset = unsafe.staticFieldOffset(allowAttachSelfField);
                unsafe.putBoolean(staticFieldBase, staticFieldOffset, true);
                System.out.println("[ArcaneVortex] 已启用自我附加");
            } catch (Exception var7) {
                Exception e = var7;
                System.err.println("[ArcaneVortex] 启用自我附加失败: " + e.getMessage());
            }

        }

        private static Unsafe getUnsafe() throws Exception {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Unsafe)field.get((Object)null);
        }

        private static void tryAlternativeAttach(Path agentPath) {
            try {
                Class<?> instImplClass = Class.forName("sun.instrument.InstrumentationImpl");
                Field field = instImplClass.getDeclaredField("mInstrumentation");
                field.setAccessible(true);
                System.out.println("[ArcaneVortex] 使用备选Agent加载方案");
            } catch (Exception var3) {
                Exception e = var3;
                System.err.println("[ArcaneVortex] 备选Agent加载方案失败: " + e.getMessage());
            }

        }

        private static String getCurrentPid() {
            String runtimeName = ManagementFactory.getRuntimeMXBean().getName();
            return runtimeName.split("@")[0];
        }
    }

}
