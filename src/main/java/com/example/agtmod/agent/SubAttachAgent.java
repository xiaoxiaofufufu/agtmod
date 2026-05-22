package com.example.agtmod.agent;

import com.sun.tools.attach.VirtualMachine;

public class SubAttachAgent {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: SubAttachAgent <pid> <agentJar>");
            System.exit(1);
        }
        String pid = args[0];
        String agentJar = args[1];
        System.out.println("[SubAttachAgent] 附加到 PID: " + pid);
        VirtualMachine vm = VirtualMachine.attach(pid);
        try {
            vm.loadAgent(agentJar);
            System.out.println("[SubAttachAgent] Agent 加载成功");
        } finally {
            vm.detach();
        }
    }
}