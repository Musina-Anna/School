package ru.hogwarts.school.service;


import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.repository.StudentRepository;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.file.StandardOpenOption.CREATE_NEW;

@Service
public class AvatarService {

    @Value("${avatars.dir.path}")
    private String avatarsDir;

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    public AvatarService(AvatarRepository avatarRepository,StudentRepository studentRepository){
        this.avatarRepository=avatarRepository;
        this.studentRepository=studentRepository;
    }

    @Transactional
    public void uploadAvatar(Long studentId, MultipartFile file)throws IOException{
        Student student=studentRepository.findById(studentId).orElseThrow();

        Path filePath=Path.of(avatarsDir,studentId+"."+getExtension(file.getOriginalFilename()));

        Files.createDirectories(filePath.getParent());
        Files.deleteIfExists(filePath);
        try(java.io.InputStream is=file.getInputStream();
            OutputStream os=Files.newOutputStream(filePath,CREATE_NEW)){
            is.transferTo(os);
        }
        Avatar avatar=avatarRepository.findAvatarByStudentId(studentId).orElse(new Avatar());
        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes());

        avatarRepository.save(avatar);
    }
    @Transactional(readOnly=true)
    public Avatar findAvatar(Long studentId){
        return avatarRepository.findAvatarByStudentId(studentId).orElse(null);
    }
    public File getAvatarFile(Long studentId){
        Avatar avatar=avatarRepository.findAvatarByStudentId(studentId).orElse(null);
        if (avatar==null){
            throw new RuntimeException("Avatar not found");
        }
        return new File(avatar.getFilePath());
    }
    private String getExtension(String fileName){
        int dotIndex=fileName.lastIndexOf(".");
        return (dotIndex==-1)?"jpg":fileName.substring(dotIndex+1);
    }
}
