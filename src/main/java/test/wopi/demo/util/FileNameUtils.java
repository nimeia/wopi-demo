package test.wopi.demo.util;

import java.util.regex.Pattern;

public class FileNameUtils {

    private static final Pattern ILLEGAL_CHARS = Pattern.compile("[\\\\/:*?\"<>|]");
    private static final Pattern UTF7_PATTERN = Pattern.compile("\\+(?:[A-Za-z0-9/]+)-"); // 匹配 UTF-7 编码段
    private static final String[] RESERVED_NAMES = {
            "CON", "PRN", "AUX", "NUL",
            "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
            "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"
    };

    /**
     * 清理文件名，包括非法字符、路径穿越、UTF-7 编码段、保留名。
     * @param original 原始文件名
     * @return 合法安全的文件名
     */
    public static String sanitizeFileName(String original) {
        if (original == null || original.trim().isEmpty()) {
            return "newfile";
        }

        // 1. 移除 UTF-7 编码段（如 +ADw-）
        String name = UTF7_PATTERN.matcher(original).replaceAll("_");

        // 2. 移除路径穿越
        name = name.replaceAll("\\.\\.", "");

        // 3. 替换非法字符
        name = ILLEGAL_CHARS.matcher(name).replaceAll("_");

        // 4. 去除头尾空格或点
        name = name.trim().replaceAll("[. ]+$", "");

        if (name.isEmpty()) {
            throw new RuntimeException("file name isEmpty");
        }

        // 5. 检查是否是保留关键字
        String baseName = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
        for (String reserved : RESERVED_NAMES) {
            if (reserved.equalsIgnoreCase(baseName)) {
                name = "_" + name;
                break;
            }
        }

        return name;
    }
}
