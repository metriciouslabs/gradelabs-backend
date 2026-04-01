package com.gradelabs.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gradelabs.entity.Chapter;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ChapterRepository {

    private final D1Client d1Client;

    public ChapterRepository(D1Client d1Client) {
        this.d1Client = d1Client;
    }

//    public Chapter save(Chapter chapter) {
//        String sql = "INSERT INTO chapters (subject_id, name, order_index) VALUES (?, ?, ?)";
//        d1Client.executeQuery(sql,
//                chapter.getSubjectId(),
//                chapter.getName(),
//                chapter.getOrderIndex());
//        return chapter;
//    }

//    public Chapter save(Chapter chapter) {
//        String sql = "INSERT INTO chapters (subject_id, name, order_index) VALUES (?, ?, ?)";
//        d1Client.executeQuery(sql, chapter.getSubjectId(), chapter.getName(), chapter.getOrderIndex());
//        return chapter;
//    }

    public Chapter save(Chapter chapter) {
        String insertSql = "INSERT INTO chapters (subject_id, name, order_index) VALUES (?, ?, ?)";
        d1Client.executeQuery(insertSql, chapter.getSubjectId(), chapter.getName(), chapter.getOrderIndex());

        String idSql = "SELECT last_insert_rowid() AS id";
        List<Map<String, Object>> rows = d1Client.executeQuery(idSql);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> row = rows.get(0);
            Object idObj = row.get("id");
            if (idObj != null) {
                chapter.setId(((Number) idObj).longValue());
            }
        }
        return chapter;
    }



    public Optional<Chapter> findById(Long id)  {
        String sql = "SELECT * FROM chapters WHERE id = ?";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(mapToChapter(rows.get(0)));
    }

    public List<Chapter> findBySubjectId(Long subjectId)  {
        String sql = "SELECT * FROM chapters WHERE subject_id = ? ORDER BY order_index";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql, subjectId);
        List<Chapter> chapters = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            chapters.add(mapToChapter(row));
        }
        return chapters;
    }

    public long count()  {
        String sql = "SELECT COUNT(*) as count FROM chapters";
        List<Map<String, Object>> rows = d1Client.executeQuery(sql);
        if (rows.isEmpty()) return 0;
        return (long) rows.get(0).get("count");
    }

    private Chapter mapToChapter(Map<String, Object> row) {
        Chapter chapter = new Chapter();
        chapter.setId(((Number) row.get("id")).longValue());
        chapter.setSubjectId(((Number) row.get("subject_id")).longValue());
        chapter.setName((String) row.get("name"));
        chapter.setOrderIndex(((Number) row.get("order_index")).intValue());
        return chapter;
    }
}