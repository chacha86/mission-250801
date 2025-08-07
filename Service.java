package org.example;

import org.example.enums.LevelSet;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Service {

    public static List<WiseSaying> WiseSayingList = new ArrayList<>();
    public static Integer currentLastQuoteId = 0;

    public static void loadQuotesFromFile() {
        String baseDir = "./db/wiseSaying/";
        int lastQuoteId = -1;

        Path lastIdPath = Paths.get(baseDir, "lastId.txt");
        if (Files.exists(lastIdPath)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(lastIdPath.toFile()))) {
                lastQuoteId = Integer.parseInt(reader.readLine());
            } catch (IOException | NumberFormatException e) {
                System.out.println("lastId.txt 파일을 읽는 중 오류가 발생했습니다: " + e.getMessage());
                lastQuoteId = -1;
            }
        }

        for (int i = 0; i <= lastQuoteId; i++) {
            Path filePath = Paths.get(baseDir, i + ".json");

            if (!Files.exists(filePath)) {
                continue;
            }

            WiseSaying wiseSaying = Util.jsonReader(i);
            if (wiseSaying.isFlag()) {
                WiseSayingList.add(wiseSaying);
                currentLastQuoteId = lastQuoteId;
            }
        }
    }

    public static List<WiseSaying> processQuoteRegistration(int level) {
        System.out.println("명언을 입력해주세요.");
        String quote = Util.getUserInput();
        System.out.println("명언 :" + quote);

        System.out.println("작가를 입력해주세요.");
        String author = Util.getUserInput();
        System.out.println("작가 :" + author);

        if (level >= LevelSet.LEVEL_4.getValue()) {
            currentLastQuoteId++;
            WiseSayingList.add(new WiseSaying(currentLastQuoteId, quote, author, true));
        }
        return WiseSayingList;
    }

    public static void viewQuote() {
        for (int i = 0; i < WiseSayingList.size(); i++) {
            WiseSaying wiseSaying = WiseSayingList.get(i);
            if (wiseSaying.isFlag()) {
                System.out.println(wiseSaying.getId()+1 + " / " + wiseSaying.getQuote() + " / " + wiseSaying.getAuthor());
            } else {
                continue;
            }
        }
    }

    public static void deleteQuote(int level) {
        System.out.println("삭제하실 명언 번호를 입력해주세요.");
        int id;
        try {
            id = Integer.parseInt(Util.getUserInput()); 
        } catch (NumberFormatException e) {
            System.out.println("숫자만 입력할 수 있습니다.");
            return; 
        }

        int index = id - 1;

        if (index < 0 || index >= WiseSayingList.size()) {
            System.out.println("존재하지 않는 명언 번호입니다.");
            return; 
        }

        WiseSaying wiseSayingToDelete = WiseSayingList.get(index);
        if (wiseSayingToDelete.isFlag()) {
            wiseSayingToDelete.setFlag(false);
            System.out.println("성공적으로 삭제 되었습니다.");
        } else {
            System.out.println("이미 삭제된 명언입니다.");
        }
    }

    public static void updateQuote(int level) {
        System.out.println("수정하실 명언 번호를 입력해주세요.");
        int id;
        try {
            id = Integer.parseInt(Util.getUserInput());
        } catch (NumberFormatException e) {
            System.out.println("숫자만 입력할 수 있습니다.");
            return;
        }

        int index = id - 1;

        if (index < 0 || index >= WiseSayingList.size()) {
            System.out.println("존재하지 않는 명언 번호입니다.");
            return;
        }

        WiseSaying wiseSayingToUpdate = WiseSayingList.get(index);

        if (!wiseSayingToUpdate.isFlag()) {
            System.out.println("삭제된 명언은 수정할 수 없습니다.");
            return;
        }

        System.out.println("수정하실 명언 내용을 입력해주세요.");
        String quote = Util.getUserInput();

        if (quote == null || quote.trim().isEmpty()) {
            System.out.println("명언 내용은 비워둘 수 없습니다.");
            return;
        }

        wiseSayingToUpdate.setQuote(quote);
        System.out.println("성공적으로 수정되었습니다.");
    }

    public static void buildQuote() {
        String absolutePath = "./db/wiseSaying/data.json";
        try {
              Path filePath = Paths.get(absolutePath);
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                    System.out.println("data.json 파일의 내용이 갱신되었습니다.");
                } else {
                    System.out.println("빌드에 성공했습니다.");
                }
            FileOutputStream fileOutputStream = new FileOutputStream(absolutePath);
            String word = Util.jsonBuilderToList(WiseSayingList);
            byte b[] = word.getBytes();
            fileOutputStream.write(b);
            fileOutputStream.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void makeJsonFile() {
        String absolutePath = "./db/wiseSaying/";
        try {
            for(WiseSaying wiseSaying : WiseSayingList) {
                FileOutputStream fileOutputStream = new FileOutputStream(absolutePath+wiseSaying.getId()+".json");
                String word = Util.jsonBuilder(wiseSaying);
                byte b[] = word.getBytes();
                fileOutputStream.write(b);
                fileOutputStream.close();
            }
            FileOutputStream fileOutputStream = new FileOutputStream(absolutePath+"lastId.txt");
            String word = currentLastQuoteId.toString();
            byte b[] = word.getBytes();
            fileOutputStream.write(b);
            fileOutputStream.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }

}