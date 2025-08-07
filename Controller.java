// 개선된 Controller.java
package org.example;

import org.example.enums.ModSet;

public class Controller {

    public static void runWishSay(int level , int mod) {
        if (mod == ModSet.MAIN.getValue()) {
            Service.loadQuotesFromFile();
            Util.showAppHeader();
        }

        while(true) {
            System.out.println("다음 명령을 내려주세요.");
            Util.showMenuCommands("1.등록 2.조회 3.수정 4.삭제 5.빌드 6.종료"); // 루프 안에서 매번 출력
            int commandType = -1;
            try{
                commandType = Util.getCommendInput();
            } catch (NullPointerException e){
                continue;
            }
            Util.showUserCommand(commandType);

            switch (commandType) {
                case 1:
                    Service.processQuoteRegistration(level);
                    break;
                case 2:
                    Service.viewQuote();
                    break;
                case 3:
                    Service.updateQuote(level);
                    break;
                case 4:
                    Service.deleteQuote(level);
                    break;
                case 5:
                    Service.buildQuote();
                    break;
                case 6:
                    Util.closeScanner();
                    Service.makeJsonFile();
                    return;
            }
        }
    }
}