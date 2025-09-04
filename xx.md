# 文档在线预览方案设计

## 1. 项目背景

基于lenovo-module-wiki-biz模块的现有架构，为Wiki知识库系统提供Excel、Word、PPT文档的在线预览功能。该方案仅使用Java语言和免费开源组件实现。

## 2. 技术选型

### 2.1 核心组件

#### 2.1.1 文档转换引擎
- **Apache POI**: 用于Excel文件(.xlsx, .xls)的读取和转换
- **Apache POI XWPF**: 用于Word文档(.docx)的读取和转换
- **Apache POI XSLF**: 用于PowerPoint(.pptx)的读取和转换
- **Apache PDFBox**: 用于PDF文件的处理和转换
- **iText**: 用于生成PDF文件

#### 2.1.2 文档预览方案
- **Apache POI**: 用于Office文档的读取和转换
- **Apache FOP**: 用于XML到PDF的转换
- **Apache PDFBox**: 用于PDF文件的处理和生成
- **OpenPDF**: 用于PDF生成（iText的开源分支）

#### 2.1.3 前端预览组件
- **PDF.js**: Mozilla开源的PDF预览组件
- **SheetJS**: 用于Excel文件的Web端预览
- **Office Web Viewer**: 微软提供的在线预览服务（可选）

### 2.2 技术栈对比

| 功能 | 推荐方案 | 备选方案 | 说明 |
|------|----------|----------|------|
| Excel预览 | Apache POI + SheetJS | Apache POI + 转换为HTML | 支持复杂格式 |
| Word预览 | Apache POI + 转换为HTML | Apache POI + 转换为PDF | 保持格式完整性 |
| PPT预览 | Apache POI + 转换为HTML | Apache POI + 转换为PDF | 支持基本格式 |
| 通用预览 | 转换为HTML + 浏览器渲染 | 转换为PDF + PDF.js | 跨平台兼容性好 |

## 3. 架构设计

### 3.1 整体架构

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   前端预览组件   │    │   文档转换服务   │    │   文件存储服务   │
│                 │    │                 │    │                 │
│ - PDF.js        │◄──►│ - Apache POI    │◄──►│ - 本地文件系统   │
│ - SheetJS       │    │ - Apache PDFBox │    │ - 云存储        │
│ - 浏览器渲染    │    │ - OpenPDF       │    │ - 数据库        │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │   Wiki模块      │
                    │                 │
                    │ - 文件管理      │
                    │ - 权限控制      │
                    │ - 预览接口      │
                    └─────────────────┘
```

### 3.2 核心模块设计

#### 3.2.1 文档转换模块 (DocumentConverterService)
```java
@Service
public class DocumentConverterService {
    
    /**
     * 转换文档为PDF
     */
    public File convertToPdf(File sourceFile, String targetPath);
    
    /**
     * 转换文档为HTML
     */
    public String convertToHtml(File sourceFile);
    
    /**
     * 转换Excel为JSON数据
     */
    public List<Map<String, Object>> convertExcelToJson(File excelFile);
    
    /**
     * 转换Word为HTML
     */
    public String convertWordToHtml(File wordFile);
    
    /**
     * 转换PowerPoint为HTML
     */
    public String convertPowerPointToHtml(File pptFile);
    
    /**
     * 获取文档预览信息
     */
    public DocumentPreviewInfo getPreviewInfo(File file);
}
```

#### 3.2.2 文档预览模块 (DocumentPreviewService)
```java
@Service
public class DocumentPreviewService {
    
    /**
     * 生成文档预览
     */
    public PreviewResult generatePreview(WikiPageFile pageFile);
    
    /**
     * 获取预览URL
     */
    public String getPreviewUrl(String fileUuid);
    
    /**
     * 清理预览缓存
     */
    public void clearPreviewCache(String fileUuid);
}
```

#### 3.2.3 文件类型识别模块 (FileTypeDetector)
```java
@Component
public class FileTypeDetector {
    
    /**
     * 检测文件类型
     */
    public FileType detectFileType(File file);
    
    /**
     * 获取文件MIME类型
     */
    public String getMimeType(File file);
    
    /**
     * 检查是否支持预览
     */
    public boolean isPreviewSupported(File file);
}
```

## 4. 实现方案

### 4.1 数据库设计

#### 4.1.1 扩展WikiPageFile表
```sql
-- 在现有的wiki_page_file表中添加预览相关字段
ALTER TABLE wiki_page_file ADD COLUMN preview_url VARCHAR(500) COMMENT '预览URL';
ALTER TABLE wiki_page_file ADD COLUMN preview_status TINYINT DEFAULT 0 COMMENT '预览状态：0-未生成，1-生成中，2-已生成，3-生成失败';
ALTER TABLE wiki_page_file ADD COLUMN preview_error VARCHAR(500) COMMENT '预览错误信息';
ALTER TABLE wiki_page_file ADD COLUMN file_type VARCHAR(50) COMMENT '文件类型';
ALTER TABLE wiki_page_file ADD COLUMN mime_type VARCHAR(100) COMMENT 'MIME类型';
```

#### 4.1.2 预览缓存表
```sql
CREATE TABLE wiki_preview_cache (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_uuid VARCHAR(64) NOT NULL COMMENT '文件UUID',
    preview_path VARCHAR(500) NOT NULL COMMENT '预览文件路径',
    preview_type VARCHAR(20) NOT NULL COMMENT '预览类型：pdf/html/json',
    file_size BIGINT COMMENT '预览文件大小',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    expire_time DATETIME COMMENT '过期时间',
    INDEX idx_file_uuid (file_uuid),
    INDEX idx_expire_time (expire_time)
) COMMENT '文档预览缓存表';
```

### 4.2 核心服务实现

#### 4.2.1 文档转换服务
```java
@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentConverterService {
    
    @Value("${wiki.preview.temp-path:${java.io.tmpdir}/wiki-preview}")
    private String tempPath;
    
    private final FileTypeDetector fileTypeDetector;
    
    /**
     * 转换文档为PDF
     */
    public File convertToPdf(File sourceFile, String targetPath) throws Exception {
        FileType fileType = fileTypeDetector.detectFileType(sourceFile);
        
        switch (fileType) {
            case EXCEL:
                return convertExcelToPdf(sourceFile, targetPath);
            case WORD:
                return convertWordToPdf(sourceFile, targetPath);
            case POWERPOINT:
                return convertPowerPointToPdf(sourceFile, targetPath);
            default:
                throw new UnsupportedOperationException("不支持的文件类型: " + fileType);
        }
    }
    
    /**
     * 转换文档为HTML
     */
    public String convertToHtml(File sourceFile) throws Exception {
        FileType fileType = fileTypeDetector.detectFileType(sourceFile);
        
        switch (fileType) {
            case EXCEL:
                return convertExcelToHtml(sourceFile);
            case WORD:
                return convertWordToHtml(sourceFile);
            case POWERPOINT:
                return convertPowerPointToHtml(sourceFile);
            default:
                throw new UnsupportedOperationException("不支持的文件类型: " + fileType);
        }
    }
    
    /**
     * 转换Excel为PDF
     */
    private File convertExcelToPdf(File excelFile, String targetPath) throws Exception {
        try (Workbook workbook = WorkbookFactory.create(excelFile)) {
            // 先转换为HTML，再转换为PDF
            String htmlContent = convertExcelToHtml(excelFile);
            return convertHtmlToPdf(htmlContent, targetPath);
        }
    }
    
    /**
     * 转换Excel为HTML
     */
    private String convertExcelToHtml(File excelFile) throws Exception {
        try (Workbook workbook = WorkbookFactory.create(excelFile)) {
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
            html.append("<style>");
            html.append("table { border-collapse: collapse; width: 100%; }");
            html.append("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
            html.append("th { background-color: #f2f2f2; }");
            html.append("</style></head><body>");
            
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                html.append("<h2>").append(sheet.getSheetName()).append("</h2>");
                html.append("<table>");
                
                // 处理表头
                Row headerRow = sheet.getRow(0);
                if (headerRow != null) {
                    html.append("<thead><tr>");
                    for (Cell cell : headerRow) {
                        html.append("<th>").append(getCellValue(cell)).append("</th>");
                    }
                    html.append("</tr></thead>");
                }
                
                // 处理数据行
                html.append("<tbody>");
                for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                    Row row = sheet.getRow(rowNum);
                    if (row != null) {
                        html.append("<tr>");
                        for (Cell cell : row) {
                            html.append("<td>").append(getCellValue(cell)).append("</td>");
                        }
                        html.append("</tr>");
                    }
                }
                html.append("</tbody></table>");
            }
            
            html.append("</body></html>");
            return html.toString();
        }
    }
    
    /**
     * 转换Word为PDF
     */
    private File convertWordToPdf(File wordFile, String targetPath) throws Exception {
        // 先转换为HTML，再转换为PDF
        String htmlContent = convertWordToHtml(wordFile);
        return convertHtmlToPdf(htmlContent, targetPath);
    }
    
    /**
     * 转换Word为HTML
     */
    private String convertWordToHtml(File wordFile) throws Exception {
        try (FileInputStream fis = new FileInputStream(wordFile)) {
            XWPFDocument document = new XWPFDocument(fis);
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
            html.append("<style>");
            html.append("body { font-family: Arial, sans-serif; line-height: 1.6; }");
            html.append("h1, h2, h3 { color: #333; }");
            html.append("p { margin: 10px 0; }");
            html.append("table { border-collapse: collapse; width: 100%; margin: 10px 0; }");
            html.append("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
            html.append("</style></head><body>");
            
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                if (!text.trim().isEmpty()) {
                    html.append("<p>").append(escapeHtml(text)).append("</p>");
                }
            }
            
            for (XWPFTable table : document.getTables()) {
                html.append("<table>");
                for (XWPFTableRow row : table.getRows()) {
                    html.append("<tr>");
                    for (XWPFTableCell cell : row.getTableCells()) {
                        html.append("<td>").append(escapeHtml(cell.getText())).append("</td>");
                    }
                    html.append("</tr>");
                }
                html.append("</table>");
            }
            
            html.append("</body></html>");
            return html.toString();
        }
    }
    
    /**
     * 转换PowerPoint为PDF
     */
    private File convertPowerPointToPdf(File pptFile, String targetPath) throws Exception {
        // 先转换为HTML，再转换为PDF
        String htmlContent = convertPowerPointToHtml(pptFile);
        return convertHtmlToPdf(htmlContent, targetPath);
    }
    
    /**
     * 转换PowerPoint为HTML
     */
    private String convertPowerPointToHtml(File pptFile) throws Exception {
        try (FileInputStream fis = new FileInputStream(pptFile)) {
            XMLSlideShow slideShow = new XMLSlideShow(fis);
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
            html.append("<style>");
            html.append("body { font-family: Arial, sans-serif; }");
            html.append(".slide { page-break-after: always; margin: 20px; }");
            html.append("h1, h2, h3 { color: #333; }");
            html.append("p { margin: 10px 0; }");
            html.append("</style></head><body>");
            
            for (XSLFSlide slide : slideShow.getSlides()) {
                html.append("<div class='slide'>");
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape) {
                        XSLFTextShape textShape = (XSLFTextShape) shape;
                        for (XSLFTextParagraph paragraph : textShape.getTextParagraphs()) {
                            String text = paragraph.getText();
                            if (!text.trim().isEmpty()) {
                                html.append("<p>").append(escapeHtml(text)).append("</p>");
                            }
                        }
                    }
                }
                html.append("</div>");
            }
            
            html.append("</body></html>");
            return html.toString();
        }
    }
    
         /**
      * 转换HTML为PDF
      */
     private File convertHtmlToPdf(String htmlContent, String targetPath) throws Exception {
         // 使用Apache PDFBox将HTML转换为PDF
         PDDocument document = new PDDocument();
         PDPage page = new PDPage();
         document.addPage(page);
         
         try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
             // 设置字体
             PDFont font = PDType1Font.HELVETICA;
             contentStream.setFont(font, 12);
             
             // 解析HTML内容并提取文本
             String textContent = extractTextFromHtml(htmlContent);
             
             // 分行处理文本
             String[] lines = textContent.split("\n");
             float y = page.getMediaBox().getHeight() - 50;
             
             for (String line : lines) {
                 if (y < 50) {
                     // 创建新页面
                     page = new PDPage();
                     document.addPage(page);
                     contentStream.close();
                     contentStream = new PDPageContentStream(document, page);
                     contentStream.setFont(font, 12);
                     y = page.getMediaBox().getHeight() - 50;
                 }
                 
                 contentStream.beginText();
                 contentStream.newLineAtOffset(50, y);
                 contentStream.showText(line);
                 contentStream.endText();
                 y -= 15;
             }
         }
         
         document.save(targetPath);
         document.close();
         
         return new File(targetPath);
     }
     
     /**
      * 从HTML中提取纯文本
      */
     private String extractTextFromHtml(String htmlContent) {
         // 简单的HTML标签清理
         return htmlContent
             .replaceAll("<[^>]*>", "")
             .replaceAll("&nbsp;", " ")
             .replaceAll("&amp;", "&")
             .replaceAll("&lt;", "<")
             .replaceAll("&gt;", ">")
             .replaceAll("&quot;", "\"")
             .replaceAll("&#39;", "'")
             .trim();
     }
    
    /**
     * 获取单元格值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return escapeHtml(cell.getStringCellValue());
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return escapeHtml(cell.getCellFormula());
            default:
                return "";
        }
    }
    
    /**
     * HTML转义
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
}
```

#### 4.2.2 文件类型检测器
```java
@Component
@Slf4j
public class FileTypeDetector {
    
    private static final Map<String, FileType> EXTENSION_MAP = new HashMap<>();
    private static final Map<String, String> MIME_TYPE_MAP = new HashMap<>();
    
    static {
        // Excel文件
        EXTENSION_MAP.put(".xlsx", FileType.EXCEL);
        EXTENSION_MAP.put(".xls", FileType.EXCEL);
        MIME_TYPE_MAP.put(".xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        MIME_TYPE_MAP.put(".xls", "application/vnd.ms-excel");
        
        // Word文件
        EXTENSION_MAP.put(".docx", FileType.WORD);
        EXTENSION_MAP.put(".doc", FileType.WORD);
        MIME_TYPE_MAP.put(".docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        MIME_TYPE_MAP.put(".doc", "application/msword");
        
        // PowerPoint文件
        EXTENSION_MAP.put(".pptx", FileType.POWERPOINT);
        EXTENSION_MAP.put(".ppt", FileType.POWERPOINT);
        MIME_TYPE_MAP.put(".pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        MIME_TYPE_MAP.put(".ppt", "application/vnd.ms-powerpoint");
        
        // PDF文件
        EXTENSION_MAP.put(".pdf", FileType.PDF);
        MIME_TYPE_MAP.put(".pdf", "application/pdf");
    }
    
    /**
     * 检测文件类型
     */
    public FileType detectFileType(File file) {
        String fileName = file.getName();
        String extension = getFileExtension(fileName);
        return EXTENSION_MAP.getOrDefault(extension.toLowerCase(), FileType.UNKNOWN);
    }
    
    /**
     * 获取MIME类型
     */
    public String getMimeType(File file) {
        String fileName = file.getName();
        String extension = getFileExtension(fileName);
        return MIME_TYPE_MAP.getOrDefault(extension.toLowerCase(), "application/octet-stream");
    }
    
    /**
     * 检查是否支持预览
     */
    public boolean isPreviewSupported(File file) {
        FileType fileType = detectFileType(file);
        return fileType != FileType.UNKNOWN;
    }
    
    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex) : "";
    }
}
```

#### 4.2.3 文档预览服务
```java
@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentPreviewService {
    
    @Value("${wiki.preview.cache-path:${wiki.doc.wiki.upload-path}/preview}")
    private String previewCachePath;
    
    @Value("${wiki.preview.cache-expire-hours:24}")
    private int cacheExpireHours;
    
    private final DocumentConverterService converterService;
    private final FileTypeDetector fileTypeDetector;
    private final WikiPageFileService wikiPageFileService;
    private final WikiPreviewCacheService previewCacheService;
    
    /**
     * 生成文档预览
     */
    public PreviewResult generatePreview(WikiPageFile pageFile) {
        try {
            // 检查文件是否存在
            File sourceFile = new File(pageFile.getFileUrl());
            if (!sourceFile.exists()) {
                return PreviewResult.error("文件不存在");
            }
            
            // 检查是否支持预览
            if (!fileTypeDetector.isPreviewSupported(sourceFile)) {
                return PreviewResult.error("不支持的文件类型");
            }
            
            // 检查缓存
            WikiPreviewCache cache = previewCacheService.getCache(pageFile.getUuid());
            if (cache != null && !isCacheExpired(cache)) {
                return PreviewResult.success(cache.getPreviewPath());
            }
            
            // 生成预览
            FileType fileType = fileTypeDetector.detectFileType(sourceFile);
            String previewPath = generatePreviewFile(sourceFile, fileType, pageFile.getUuid());
            
            // 保存缓存
            savePreviewCache(pageFile.getUuid(), previewPath, fileType);
            
            // 更新文件状态
            updateFilePreviewStatus(pageFile, PreviewStatus.SUCCESS, null);
            
            return PreviewResult.success(previewPath);
            
        } catch (Exception e) {
            log.error("生成预览失败", e);
            updateFilePreviewStatus(pageFile, PreviewStatus.FAILED, e.getMessage());
            return PreviewResult.error("生成预览失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取预览URL
     */
    public String getPreviewUrl(String fileUuid) {
        return "/wiki/preview/view?uuid=" + fileUuid;
    }
    
    /**
     * 生成预览文件
     */
    private String generatePreviewFile(File sourceFile, FileType fileType, String fileUuid) throws Exception {
        String previewDir = previewCachePath + "/" + fileUuid;
        File dir = new File(previewDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        switch (fileType) {
            case EXCEL:
                return generateExcelPreview(sourceFile, previewDir);
            case WORD:
            case POWERPOINT:
                return generateOfficePreview(sourceFile, previewDir);
            case PDF:
                return sourceFile.getAbsolutePath();
            default:
                throw new UnsupportedOperationException("不支持的文件类型");
        }
    }
    
         /**
      * 生成Excel预览
      */
     private String generateExcelPreview(File excelFile, String previewDir) throws Exception {
         // 转换为JSON数据供前端SheetJS使用
         List<Map<String, Object>> sheetData = converterService.convertExcelToJson(excelFile);
         
         String jsonPath = previewDir + "/data.json";
         try (FileWriter writer = new FileWriter(jsonPath)) {
             new ObjectMapper().writeValue(writer, sheetData);
         }
         
         return jsonPath;
     }
     
     /**
      * 生成Office文档预览
      */
     private String generateOfficePreview(File officeFile, String previewDir) throws Exception {
         // 优先生成HTML预览，提供更好的用户体验
         String htmlPath = previewDir + "/preview.html";
         String htmlContent = converterService.convertToHtml(officeFile);
         
         try (FileWriter writer = new FileWriter(htmlPath)) {
             writer.write(htmlContent);
         }
         
         return htmlPath;
     }
}
```

### 4.3 控制器实现

#### 4.3.1 预览控制器
```java
@RestController
@RequestMapping("/wiki/preview")
@RequiredArgsConstructor
@Slf4j
public class DocumentPreviewController {
    
    private final DocumentPreviewService previewService;
    private final WikiPageFileService wikiPageFileService;
    private final FileTypeDetector fileTypeDetector;
    
    /**
     * 生成文档预览
     */
    @PostMapping("/generate")
    @AuthMan
    public ResponseJson<Object> generatePreview(@RequestParam String fileUuid) {
        try {
            WikiPageFile pageFile = wikiPageFileService.getByUuid(fileUuid);
            if (pageFile == null) {
                return DocResponseJson.warn("文件不存在");
            }
            
            PreviewResult result = previewService.generatePreview(pageFile);
            if (result.isSuccess()) {
                return DocResponseJson.ok(result.getData());
            } else {
                return DocResponseJson.warn(result.getMessage());
            }
        } catch (Exception e) {
            log.error("生成预览失败", e);
            return DocResponseJson.error("生成预览失败");
        }
    }
    
    /**
     * 查看预览
     */
    @GetMapping("/view")
    public void viewPreview(@RequestParam String fileUuid, HttpServletResponse response) {
        try {
            WikiPageFile pageFile = wikiPageFileService.getByUuid(fileUuid);
            if (pageFile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }
            
            File sourceFile = new File(pageFile.getFileUrl());
            if (!sourceFile.exists()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }
            
            FileType fileType = fileTypeDetector.detectFileType(sourceFile);
            String mimeType = fileTypeDetector.getMimeType(sourceFile);
            
            // 设置响应头
            response.setContentType(mimeType);
            response.setHeader("Content-Disposition", "inline; filename=\"" + pageFile.getFileName() + "\"");
            
            // 输出文件内容
            try (FileInputStream fis = new FileInputStream(sourceFile);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
            
        } catch (Exception e) {
            log.error("查看预览失败", e);
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "查看预览失败");
            } catch (IOException ex) {
                log.error("发送错误响应失败", ex);
            }
        }
    }
    
    /**
     * 获取预览状态
     */
    @GetMapping("/status")
    public ResponseJson<Object> getPreviewStatus(@RequestParam String fileUuid) {
        try {
            WikiPageFile pageFile = wikiPageFileService.getByUuid(fileUuid);
            if (pageFile == null) {
                return DocResponseJson.warn("文件不存在");
            }
            
            Map<String, Object> status = new HashMap<>();
            status.put("previewStatus", pageFile.getPreviewStatus());
            status.put("previewUrl", pageFile.getPreviewUrl());
            status.put("error", pageFile.getPreviewError());
            
            return DocResponseJson.ok(status);
        } catch (Exception e) {
            log.error("获取预览状态失败", e);
            return DocResponseJson.error("获取预览状态失败");
        }
    }
}
```

### 4.4 前端集成

#### 4.4.1 预览组件
```javascript
// 文档预览组件
const DocumentPreview = {
    props: {
        fileUuid: String,
        fileName: String,
        fileType: String
    },
    data() {
        return {
            previewUrl: '',
            previewStatus: 0,
            loading: false,
            error: ''
        }
    },
    mounted() {
        this.initPreview();
    },
    methods: {
        async initPreview() {
            this.loading = true;
            try {
                // 检查预览状态
                const statusRes = await this.getPreviewStatus();
                if (statusRes.data.previewStatus === 2) {
                    // 预览已生成
                    this.previewUrl = statusRes.data.previewUrl;
                } else {
                    // 生成预览
                    await this.generatePreview();
                }
            } catch (error) {
                this.error = error.message;
            } finally {
                this.loading = false;
            }
        },
        
        async generatePreview() {
            const res = await this.$http.post('/wiki/preview/generate', {
                fileUuid: this.fileUuid
            });
            
            if (res.success) {
                this.previewUrl = res.data;
                this.pollPreviewStatus();
            } else {
                this.error = res.message;
            }
        },
        
        async getPreviewStatus() {
            return await this.$http.get('/wiki/preview/status', {
                params: { fileUuid: this.fileUuid }
            });
        },
        
        pollPreviewStatus() {
            const poll = async () => {
                const res = await this.getPreviewStatus();
                if (res.data.previewStatus === 2) {
                    this.previewUrl = res.data.previewUrl;
                } else if (res.data.previewStatus === 3) {
                    this.error = res.data.error;
                } else {
                    setTimeout(poll, 2000);
                }
            };
            poll();
        }
    },
    
    template: `
        <div class="document-preview">
            <div v-if="loading" class="loading">
                <el-spinner size="large" />
                <p>正在生成预览...</p>
            </div>
            
            <div v-else-if="error" class="error">
                <el-alert :title="error" type="error" />
            </div>
            
            <div v-else-if="previewUrl" class="preview-content">
                <!-- Excel预览 -->
                <div v-if="fileType === 'excel'" class="excel-preview">
                    <div id="excel-container"></div>
                </div>
                
                                 <!-- HTML预览 -->
                 <div v-else-if="fileType === 'word' || fileType === 'powerpoint'" class="html-preview">
                     <iframe :src="previewUrl" width="100%" height="600px"></iframe>
                 </div>
                 
                 <!-- PDF预览 -->
                 <div v-else-if="fileType === 'pdf'" class="pdf-preview">
                     <iframe :src="previewUrl" width="100%" height="600px"></iframe>
                 </div>
            </div>
        </div>
    `
};
```

#### 4.4.2 Excel预览集成
```javascript
// 集成SheetJS进行Excel预览
import * as XLSX from 'xlsx';

const ExcelPreview = {
    props: ['dataUrl'],
    mounted() {
        this.loadExcelData();
    },
    methods: {
        async loadExcelData() {
            try {
                const response = await fetch(this.dataUrl);
                const data = await response.json();
                this.renderExcel(data);
            } catch (error) {
                console.error('加载Excel数据失败', error);
            }
        },
        
        renderExcel(data) {
            const container = document.getElementById('excel-container');
            
            // 创建表格
            const table = document.createElement('table');
            table.className = 'excel-table';
            
            // 渲染数据
            data.forEach((sheet, sheetIndex) => {
                const sheetDiv = document.createElement('div');
                sheetDiv.className = 'sheet';
                
                const sheetTitle = document.createElement('h3');
                sheetTitle.textContent = sheet.name || `Sheet${sheetIndex + 1}`;
                sheetDiv.appendChild(sheetTitle);
                
                const sheetTable = document.createElement('table');
                sheetTable.className = 'excel-sheet-table';
                
                // 渲染表头
                if (sheet.headers && sheet.headers.length > 0) {
                    const thead = document.createElement('thead');
                    const headerRow = document.createElement('tr');
                    sheet.headers.forEach(header => {
                        const th = document.createElement('th');
                        th.textContent = header;
                        headerRow.appendChild(th);
                    });
                    thead.appendChild(headerRow);
                    sheetTable.appendChild(thead);
                }
                
                // 渲染数据行
                if (sheet.data && sheet.data.length > 0) {
                    const tbody = document.createElement('tbody');
                    sheet.data.forEach(row => {
                        const tr = document.createElement('tr');
                        row.forEach(cell => {
                            const td = document.createElement('td');
                            td.textContent = cell;
                            tr.appendChild(td);
                        });
                        tbody.appendChild(tr);
                    });
                    sheetTable.appendChild(tbody);
                }
                
                sheetDiv.appendChild(sheetTable);
                container.appendChild(sheetDiv);
            });
        }
    }
};
```

## 5. 配置说明

### 5.1 应用配置
```yaml
# 在application.yaml中添加预览相关配置
wiki:
  preview:
    # 预览缓存路径
cache-path: ${wiki.doc.wiki.upload-path}/preview
# 临时文件路径
temp-path: ${java.io.tmpdir}/wiki-preview
# 缓存过期时间（小时）
cache-expire-hours: 24
# 最大文件大小（MB）
max-file-size: 50
# 并发转换数量
max-concurrent-conversions: 3
```

### 5.2 依赖配置
```xml
<!-- 在pom.xml中添加依赖 -->
<dependencies>
    <!-- Apache POI - Excel支持 -->
    <dependency>
        <groupId>org.apache.poi</groupId>
        <artifactId>poi</artifactId>
        <version>5.2.3</version>
    </dependency>
    <dependency>
        <groupId>org.apache.poi</groupId>
        <artifactId>poi-ooxml</artifactId>
        <version>5.2.3</version>
    </dependency>
    
    <!-- Apache POI - Word支持 -->
    <dependency>
        <groupId>org.apache.poi</groupId>
        <artifactId>poi-scratchpad</artifactId>
        <version>5.2.3</version>
    </dependency>
    
    <!-- Apache POI - PowerPoint支持 -->
    <dependency>
        <groupId>org.apache.poi</groupId>
        <artifactId>poi-ooxml-schemas</artifactId>
        <version>5.2.3</version>
    </dependency>
    
    <!-- Apache PDFBox -->
    <dependency>
        <groupId>org.apache.pdfbox</groupId>
        <artifactId>pdfbox</artifactId>
        <version>2.0.27</version>
    </dependency>
    
         <!-- Apache PDFBox - PDF处理 -->
     <dependency>
         <groupId>org.apache.pdfbox</groupId>
         <artifactId>pdfbox</artifactId>
         <version>2.0.27</version>
     </dependency>
     
     <!-- OpenPDF - PDF生成（iText的开源分支） -->
     <dependency>
         <groupId>com.github.librepdf</groupId>
         <artifactId>openpdf</artifactId>
         <version>1.3.30</version>
     </dependency>
    
    <!-- Jackson JSON处理 -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
</dependencies>
```

