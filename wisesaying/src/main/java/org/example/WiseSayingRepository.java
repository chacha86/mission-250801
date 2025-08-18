package org.example;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class WiseSayingRepository {
    private static final String DIR = "db/wiseSaying/";
    private static final String LAST_ID_FILE = DIR + "lastId.txt";

    public WiseSayingRepository() {
        File dir = new File(DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // 마지막 ID 불러오기
    public int getLastId() {
        try {
            Path path = Paths.get(LAST_ID_FILE);
            if (!Files.exists(path)) {
                return 0;
            }
            return Integer.parseInt(Files.readString(path));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // 마지막 ID 저장
    public void saveLastId(int id) {
        try {
            Files.writeString(Paths.get(LAST_ID_FILE), String.valueOf(id));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // 명언 저장 (등록 or 수정 시 덮어쓰기)
    public void save(WiseSaying wiseSaying) {
        String fileName = DIR + wiseSaying.getNumber() + ".json";
        String json = "{\n" +
                "  \"id\": " + wiseSaying.getNumber() + ",\n" +
                "  \"author\": \"" + wiseSaying.getAuthor() + "\",\n" +
                "  \"content\": \"" + wiseSaying.getContent() + "\"\n" +
                "}";
        try {
            Files.writeString(Paths.get(fileName), json);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // 명언 삭제
    public void delete(int id) {
        String fileName = DIR + id + ".json";
        File file = new File(fileName);
        if (file.exists()) {
            file.delete();
        }
    }
    // 모든 명언 불러오기
    public List<WiseSaying> loadAll() {
        List<WiseSaying> list = new ArrayList<>();
        File folder = new File(DIR);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null) return list;

        for (File file : files) {
            try {
                String content = Files.readString(file.toPath());

                // 아주 단순한 파싱 (JSON 라이브러리 없이)
                int id = Integer.parseInt(content.replaceAll("(?s).*\"id\": (\\d+).*", "$1"));
                String author = content.replaceAll("(?s).*\"author\": \"(.*?)\".*", "$1");
                String saying = content.replaceAll("(?s).*\"content\": \"(.*?)\".*", "$1");

                list.add(new WiseSaying(id, author, saying));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return list;
    }

    public void buildDataFile(List<WiseSaying> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < list.size(); i++) {
            WiseSaying ws = list.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(ws.getNumber()).append(",\n");
            sb.append("    \"content\": \"").append(ws.getContent()).append("\",\n");
            sb.append("    \"author\": \"").append(ws.getAuthor()).append("\"\n");
            sb.append("  }");

            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }

        sb.append("]");

        try {
            Files.writeString(Paths.get(DIR + "data.json"), sb.toString());
            System.out.println("data.json 파일의 내용이 갱신되었습니다.");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}