package com.back;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class App {
    private final Scanner sc = new Scanner(System.in);
    private final List<WiseSaying> list = new ArrayList<>();
    private final String PATH = "src/main/java/com/back/db/wiseSaying/";
    public void run() throws IOException {
        String s = "";
        System.out.println("== 명언 앱 ==");
        initializeFiles();
        while (!s.equals("종료")) {
            System.out.print("명령) ");
            s = sc.nextLine();
            if (s.equals("등록")) {
                createWiseSaying();
            }
            if(s.equals("목록")){
                getWiseSaying();
            }
            if(s.contains("삭제?id=")){
                deleteWiseSaying(s);
            }
            if(s.contains("수정?id=")){
                updateWiseSaying(s);
            }
            if(s.equals("빌드")){
                saveAllWiseSaying();
            }
        }

        saveWiseSaying();
    }
    public void createWiseSaying() {
        System.out.print("명언 : ");
        String content = sc.nextLine();

        System.out.print("작가 : ");
        String author = sc.nextLine();

        WiseSaying wiseSaying = new WiseSaying(list.isEmpty() ? 1 : list.getLast().id+1, content, author);
        list.add(wiseSaying);
        System.out.printf("%d번 명언이 등록되었습니다.\n", wiseSaying.getId());
    }
    public void getWiseSaying() {
        StringBuilder sb = new StringBuilder();
        sb.append("번호 / 작가 . 명언").append("\n");
        sb.append("----------------------").append("\n");
        List<WiseSaying> reversed = new ArrayList<>(list);
        Collections.reverse(reversed);
        for (WiseSaying wiseSaying : reversed) {
            sb.append("%d / %s / %s".formatted(wiseSaying.getId(), wiseSaying.getAuthor(), wiseSaying.getContent())).append("\n");
        }
        System.out.println(sb.toString().trim());
    }

    public void deleteWiseSaying(String s) {
        int deleteId = getId(s);
        int findId = findId(deleteId);
        if (findId == -1) {
            System.out.printf("%d번 명언이 존재하지 않습니다.\n", deleteId);
            return;
        }
        list.remove(findId);
        System.out.printf("%d번 명언이 삭제되었습니다.\n", deleteId);
    }

    public void updateWiseSaying(String s) {
        int updateId = getId(s);
        int findId = findId(updateId);
        if (findId == -1) {
            System.out.printf("%d번 아이디는 존재하지 않습니다.\n", updateId);
            return;
        }
        System.out.println("명언(기존) : " + list.get(findId).getContent());
        System.out.print("명언 : ");
        String updateContent = sc.nextLine();
        System.out.println("작가(기존) : " + list.get(findId).getAuthor());
        System.out.print("작가 : ");
        String updateAuthor = sc.nextLine();
        WiseSaying wiseSaying = new WiseSaying(updateId, updateContent, updateAuthor);
        list.set(findId,wiseSaying);
    }

    public int getId(String s){
        String[] split = s.split("=");
        return Integer.parseInt(split[1]);
    }

    public int findId(int id) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    public void saveWiseSaying() throws IOException {
        System.out.println("프로그램 다시 시작\n");
        System.out.println("명령) 목록");
        getWiseSaying();
        for (WiseSaying wiseSaying : list) {
            StringBuilder sb = new StringBuilder();
            String file = PATH + wiseSaying.getId() + ".json";
            FileWriter fwJson = new FileWriter(file);
            sb.append("{\n");
            sb.append("  \"id\": ").append(wiseSaying.getId()).append(",\n");
            sb.append("  \"content\": \"").append(wiseSaying.getContent()).append("\",\n");
            sb.append("  \"author\": \"").append(wiseSaying.getAuthor()).append("\"\n");
            sb.append("}");
            fwJson.write(sb.toString());
            fwJson.close();
        }
        FileWriter fwTxt = new FileWriter(PATH + "lastId.txt");
        fwTxt.write(String.valueOf(list.getLast().getId()));
        fwTxt.close();
    }

    public void saveAllWiseSaying() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for(WiseSaying wiseSaying : list){
            sb.append("  {\n");
            sb.append("    \"id\": ").append(wiseSaying.getId()).append(",\n");
            sb.append("    \"content\": \"").append(wiseSaying.getContent()).append("\",\n");
            sb.append("    \"author\": \"").append(wiseSaying.getAuthor()).append("\"\n");
            sb.append("  }");
            if(list.getLast().getId() != wiseSaying.getId()){
                sb.append(",\n");
            }
        }
        sb.append("\n]");
        String file = String.format(PATH + "data.json");
        FileWriter fw = new FileWriter(file);
        fw.write(sb.toString());
        fw.close();
        System.out.println("data.json 파일의 내용이 갱신되었습니다.");
    }

    public void initializeFiles() {
        File file = new File(PATH);
        if (file.exists() && file.isDirectory()) {
            File[] files = file.listFiles();
            if (files == null) {
                return;
            }
            for (File f : files) {
                if (f.isFile()) {
                    f.delete();
                }
            }
        }
    }
}
