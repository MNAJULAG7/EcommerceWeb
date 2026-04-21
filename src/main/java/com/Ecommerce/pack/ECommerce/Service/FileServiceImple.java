package com.Ecommerce.pack.ECommerce.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImple  implements FileService{
    @Override
    public String uploadImage(String path, MultipartFile file) throws IOException {
        String original = file.getOriginalFilename();

        String randomId = UUID.randomUUID().toString();
        //used to take the extension
        // if uuid is 1234, image.jpd, our result is 1234.jpg
        String fileName = randomId.concat(original.substring(original.lastIndexOf('.')));
        String filePath = path+ File.pathSeparator+fileName;
        File folder = new File(path);
        if(!folder.exists())
            folder.mkdir();

//        String filePath = Paths.get(path, fileName).toString();
        Files.copy(file.getInputStream(), Paths.get(filePath));
        return fileName;
    }
}
