package cn.zjw.mrs.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Base64;
import java.util.Random;

public class Base64DecodedMultipartFile implements MultipartFile {

    private final byte[] imgContent;
    private final String header;

    public Base64DecodedMultipartFile(byte[] imgContent, String header) {
        this.imgContent = imgContent;
        this.header = header.split(";")[0];
    }

    @Override
    public String getName() {
        return System.currentTimeMillis() + Math.random() + "." + "webp";
    }

    @Override
    public String getOriginalFilename() {
        return System.currentTimeMillis() + new Random().nextInt() + "." + "webp";
    }

    @Override
    public String getContentType() {
        return header.split(":")[1];
    }

    @Override
    public boolean isEmpty() {
        return imgContent == null || imgContent.length == 0;
    }

    @Override
    public long getSize() {
        return imgContent.length;
    }

    @Override
    public byte[] getBytes() throws IOException {
        return imgContent;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(imgContent);
    }

    @Override
    public void transferTo(File dest) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(imgContent);
        }
    }

    /**
     * base64转MultipartFile文件
     */
    public static MultipartFile base64ToMultipart(String base64) {
        try {
            String[] baseStrs = base64.split(",");
            byte[] decodedBytes = Base64.getDecoder().decode(baseStrs[1]);
            return new Base64DecodedMultipartFile(decodedBytes, baseStrs[0]);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 保存MultipartFile到本地
     */
    public static void approvalFile(MultipartFile fileContent, String dirPath) {
        try (InputStream inputStream = fileContent.getInputStream()) {
            String fileName = fileContent.getOriginalFilename();
            File tempFile = new File(dirPath);
            if (!tempFile.exists()) {
                tempFile.mkdirs();
            }
            try (OutputStream os = new FileOutputStream(tempFile.getPath() + File.separator + fileName)) {
                byte[] bs = new byte[1024];
                int len;
                while ((len = inputStream.read(bs)) != -1) {
                    os.write(bs, 0, len);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
