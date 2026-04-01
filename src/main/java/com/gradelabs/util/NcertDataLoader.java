package com.gradelabs.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gradelabs.entity.Chapter;
import com.gradelabs.entity.Subject;
import com.gradelabs.repository.ChapterRepository;
import com.gradelabs.repository.SubjectRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Component
public class NcertDataLoader implements CommandLineRunner {
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;

    public NcertDataLoader(SubjectRepository subjectRepository, ChapterRepository chapterRepository) {
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (subjectRepository.count() > 0) return;
        ObjectMapper mapper = new ObjectMapper();
        InputStream inputStream = new ClassPathResource("ncert-curriculum.json").getInputStream();
        List<Map<String, Object>> curriculum = mapper.readValue(inputStream, new TypeReference<>() {});
        for (Map<String, Object> classData : curriculum) {
            List<Map<String, Object>> subjects = (List<Map<String, Object>>) classData.get("subjects");
            for (Map<String, Object> subjectData : subjects) {
                Subject subject = new Subject();
                subject.setName((String) subjectData.get("name"));
                subjectRepository.save(subject);
                List<String> chapters = (List<String>) subjectData.get("chapters");
                int order = 1;
                for (String chapterName : chapters) {
                    Chapter chapter = new Chapter();
                    chapter.setSubjectId(subject.getId());
                    chapter.setName(chapterName);
                    chapter.setOrderIndex(order++);
                    chapterRepository.save(chapter);
                }
            }
        }
    }
}