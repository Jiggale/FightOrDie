package com.fod.system.persistence;

import com.fod.config.GameConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 游戏存档管理器 - JSON序列化持久化
 * <p>
 * 使用Jackson序列化游戏状态到JSON文件
 * 支持多存档槽位、自动存档、数据完整性校验
 */
public class SaveManager {

    private static final Logger log = LoggerFactory.getLogger(SaveManager.class);
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Path saveDir;

    public SaveManager() {
        String savePath = GameConfig.getInstance().getString(GameConfig.KEY_SAVE_FILE_PATH, "saves/");
        this.saveDir = Paths.get(savePath);
        try {
            Files.createDirectories(saveDir);
            log.info("存档目录已创建: {}", saveDir.toAbsolutePath());
        } catch (IOException e) {
            log.error("创建存档目录失败", e);
        }
    }

    /**
     * 保存游戏
     * @param slot 存档槽位 (1-5)
     * @param data 游戏数据
     * @return 是否成功
     */
    public boolean save(int slot, GameSaveData data) {
        if (slot < 1 || slot > 5) {
            log.warn("无效存档槽位: {}", slot);
            return false;
        }

        String filename = String.format("save_slot_%d.json", slot);
        Path filePath = saveDir.resolve(filename);

        // 原子写入：先写临时文件再重命名
        Path tempFile = saveDir.resolve(filename + ".tmp");
        try {
            mapper.writeValue(tempFile.toFile(), data);
            Files.move(tempFile, filePath, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            log.info("游戏已保存到存档槽位 {}: {}", slot, filePath.toAbsolutePath());
            return true;
        } catch (IOException e) {
            log.error("保存游戏失败", e);
            // 清理临时文件
            try { Files.deleteIfExists(tempFile); } catch (IOException ignored) {}
            return false;
        }
    }

    /**
     * 读取存档
     */
    public GameSaveData load(int slot) {
        if (slot < 1 || slot > 5) return null;

        String filename = String.format("save_slot_%d.json", slot);
        Path filePath = saveDir.resolve(filename);

        if (!Files.exists(filePath)) {
            log.info("存档槽位 {} 不存在", slot);
            return null;
        }

        // 数据完整性校验：检查文件是否有效JSON
        if (!isValidJson(filePath)) {
            log.error("存档文件损坏: {}", filePath);
            return null;
        }

        try {
            GameSaveData data = mapper.readValue(filePath.toFile(), GameSaveData.class);
            log.info("从存档槽位 {} 加载游戏成功: {}", slot, data.getSaveName());
            return data;
        } catch (IOException e) {
            log.error("加载存档失败", e);
            return null;
        }
    }

    /**
     * 列出所有存档
     */
    public int[] listSaveSlots() {
        java.util.ArrayList<Integer> slots = new java.util.ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Path filePath = saveDir.resolve(String.format("save_slot_%d.json", i));
            if (Files.exists(filePath)) {
                slots.add(i);
            }
        }
        return slots.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * 删除存档
     */
    public boolean delete(int slot) {
        if (slot < 1 || slot > 5) return false;
        Path filePath = saveDir.resolve(String.format("save_slot_%d.json", slot));
        try {
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("删除存档失败", e);
            return false;
        }
    }

    private boolean isValidJson(Path path) {
        try {
            mapper.readTree(path.toFile());
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
