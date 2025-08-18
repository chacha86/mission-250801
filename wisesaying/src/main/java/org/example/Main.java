package org.example;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("== 명언 앱 ==");
        System.out.print("명령) ");
        String input = sc.nextLine();

        while (!input.equals("종료")) {
            if (input.contains("등록")) {
                System.out.print("명언 : ");
                sc.nextLine();
                System.out.print("작가 : ");
                sc.nextLine();
            }
            if (input.contains("종료")) {
                return;
            }
        }

    }
}