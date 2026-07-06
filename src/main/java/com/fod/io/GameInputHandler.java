package com.fod.io;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 游戏输入处理器 - 统一的输入抽象层
 * 支持同步输入和带超时的异步输入
 */
public class GameInputHandler {

    private final Scanner scanner;
    private volatile boolean closed = false;

    public GameInputHandler() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * 读取整数输入（带错误恢复）
     */
    public int readInt() {
        while (!closed) {
            try {
                if (scanner.hasNextInt()) {
                    int value = scanner.nextInt();
                    scanner.nextLine(); // 消耗换行符
                    return value;
                } else {
                    String input = scanner.nextLine();
                    System.out.println("⛔ 无效输入 '" + input + "'，请输入一个数字：");
                }
            } catch (Exception e) {
                scanner.nextLine();
                System.out.println("⛔ 输入错误，请重试：");
            }
        }
        return -1;
    }

    /**
     * 读取整数输入（限定范围）
     */
    public int readIntInRange(int min, int max) {
        while (true) {
            int value = readInt();
            if (value >= min && value <= max) {
                return value;
            }
            System.out.printf("⛔ 请输入 %d 到 %d 之间的数字：%n", min, max);
        }
    }

    /**
     * 读取字符串输入
     */
    public String readLine() {
        if (closed) return "";
        try {
            return scanner.nextLine().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 带超时的异步输入（用于自动存档等场景的玩家打断）
     */
    public CompletableFuture<Integer> readIntAsync(int timeoutSeconds) {
        return CompletableFuture.supplyAsync(this::readInt)
                .orTimeout(timeoutSeconds, TimeUnit.SECONDS)
                .exceptionally(ex -> -1);
    }

    /**
     * 是/否 确认对话框
     */
    public boolean confirm(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String input = readLine().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    public void close() {
        this.closed = true;
        if (scanner != null) {
            scanner.close();
        }
    }
}
