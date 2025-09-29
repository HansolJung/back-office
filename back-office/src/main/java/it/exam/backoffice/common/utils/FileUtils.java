package it.exam.backoffice.common.utils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUtils {

    /**
     * 파일 업로드 하기
     * @param file 파일
     * @param filePath 파일 경로
     * @return
     * @throws Exception
     */
    public Map<String, Object> uploadFiles(MultipartFile file, String filePath) throws Exception {

        Map<String, Object> resultMap = new HashMap<>();
        
        if (file == null || file.isEmpty()) {
            return null;
        }

        String fileName = file.getOriginalFilename();
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
        String randName = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16);
        String storedFileName = randName + "." + extension;

        String newfilePath = filePath;
        String fullPath = newfilePath + storedFileName;
        
        File newFile = new File(fullPath);

        // 경로가 없다면 만들어준다
        if (!newFile.getParentFile().exists()) {

            // 모든 부모 파일 경로 만들기
            newFile.getParentFile().mkdirs();
        }

        newFile.createNewFile();  // 빈 파일 생성
        file.transferTo(newFile);  // 파일 복사

        resultMap.put("fileName", fileName);
        resultMap.put("storedFileName", storedFileName);
        resultMap.put("filePath", newfilePath);

        return resultMap;
    }

    /**
     * 파일 삭제하기
     * @param deleteFilePath 삭제할 파일 경로
     * @throws Exception
     */
    public void deleteFile(String deleteFilePath) throws Exception {
        File deleteFile = new File(deleteFilePath);

        if (deleteFile.exists()) {
            deleteFile.delete();
        }
    }
}
