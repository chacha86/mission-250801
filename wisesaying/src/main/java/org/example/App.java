package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    private Scanner sc = new Scanner(System.in);
    private List<WiseSaying> list = new ArrayList<>();
    private int number = 0;
    private String author;
    private String content;
    private String input;

    private WiseSayingRepository repository = new WiseSayingRepository();

    public void run(){
        // 프로그램 시작 시 lastId 불러오기 + 모든 명언 불러오기
        number = repository.getLastId();
        list = repository.loadAll();

        System.out.println("== 명언 앱 ==");

        while(true){
            System.out.print("명령) ");
            input =  sc.nextLine();

            if (input.equals("등록")) {
                actionWrite();
            } else if (input.equals("목록")) {
                actionList();
            } else if (input.startsWith("삭제?id=")) {
                actionDelete();
            } else if (input.startsWith("수정?id=")) {
                actionModify();
            } else if (input.equals("빌드")) {
                actionBuild();
            } else {
                break;
            }
        }
    }

    public void actionWrite(){
        System.out.print("명언 : ");
        content = sc.nextLine();
        System.out.print("작가 : ");
        author = sc.nextLine();
        System.out.println(++number + "번 명언이 등록되었습니다.");

        WiseSaying wiseSaying = new WiseSaying(number, author, content);
        list.add(wiseSaying);

        repository.save(wiseSaying);      // 파일 저장
        repository.saveLastId(number);    // lastId 갱신
    }

    public void actionList(){
        System.out.println("번호 / 작가 / 명언");
        System.out.println("----------------------");

        for (int i = list.size() - 1; i >= 0; i--) {
            list.get(i).up();
        }
    }

    public void actionDelete() {
        String idStr = input.substring("삭제?id=".length());
        int id = Integer.parseInt(idStr);
        boolean found = false;

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getNumber() == id) {
                list.remove(i);
                repository.delete(id); // 파일도 삭제
                System.out.println(id + "번 명언이 삭제되었습니다.");
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println(id + "번 명언은 존재하지 않습니다.");
        }
    }

    public void actionModify() {
        String idStr = input.substring("수정?id=".length());
        int id = Integer.parseInt(idStr);
        boolean found = false;

        for (WiseSaying wiseSaying : list) {
            if (wiseSaying.getNumber() == id) {
                wiseSaying.editWiseSaying();
                repository.save(wiseSaying); // 수정된 내용 파일에도 저장
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println(id + "번 명언은 존재하지 않습니다.");
        }
    }
    public void actionBuild() {
        repository.buildDataFile(list);
    }
}