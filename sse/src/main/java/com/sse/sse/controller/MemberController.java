package com.sse.sse.controller;

import com.sse.sse.aggregate.enums.MemberStatus;
import com.sse.sse.common.MyUtil;
import com.sse.sse.dto.member.SignInDto;
import com.sse.sse.dto.member.SignupDto;
import com.sse.sse.service.MemberService;

import java.util.Scanner;

public class MemberController {
    private static final MemberService memberService = new MemberService();
    public void signup() {
        System.out.println("회원가입을 시작합니다.");

        String email = "";
        while(true) {
            email = MyUtil.checkInputText("이메일", "이메일을 입력해주세요: ");
            if (memberService.getMemberId(email) < 0) break;
            System.out.println("중복된 이메일입니다.");
        }
        String password = MyUtil.checkInputText("비밀번호", "비밀번호를 입력해주세요: ");
        String nickname = MyUtil.checkInputText("닉네임", "닉네임을 입력해주세요: ");

        SignupDto dto = new SignupDto(email, password, nickname);

        if (memberService.signup(dto) > 0) {
            System.out.println("환영합니다! 성공적으로 회원 가입되었습니다.");
        } else {
            System.out.println("회원 가입에 실패하였습니다.");
        }
    }

    public void signIn() {
        System.out.println("로그인을 시작합니다.");

        String email = MyUtil.checkInputText("이메일", "이메일을 입력해주세요: ");
        String password = MyUtil.checkInputText("비밀번호", "비밀번호를 입력해주세요: ");

        SignInDto dto = new SignInDto(email, password);
        Long attemptMemberId = memberService.checkPassword(dto);

        if (attemptMemberId > 0) {
            System.out.println("로그인에 성공하였습니다.");
            memberService.putSignedInMember(attemptMemberId);
        } else {
            System.out.println("로그인에 실패하였습니다. 이메일/비밀번호를 다시 확인해주세요.");
        }
    }

    public void signOut() {
        System.out.println("로그아웃을 시작합니다.");

        String email = MyUtil.checkInputText("이메일", "이메일을 입력해주세요: ");
        if(memberService.getMemberId(email) < 0) {
            System.out.println("회원이 아닙니다.");
        } else if(!memberService.signOut(email)) {
            System.out.println("현재 로그인 상태가 아닙니다.");
        } else {
            System.out.println("로그아웃에 성공하였습니다.");
        }
    }

    public void deactivate() {
        System.out.println("회원 탈퇴를 진행합니다.");

        String email = MyUtil.checkInputText("이메일", "이메일을 입력해주세요: ");
        String password = MyUtil.checkInputText("비밀번호", "비밀번호를 입력해주세요: ");

        SignInDto dto = new SignInDto(email, password);
        Long attemptMemberId = memberService.checkPassword(dto);

        if(memberService.getMemberId(email) < 0) {
            System.out.println("회원이 아닙니다.");
        } else if (memberService.getMemberStatus(attemptMemberId) != MemberStatus.ACTIVE) {
            System.out.println("이미 탈퇴한 회원입니다.");
        } else if (attemptMemberId < 0) {
            System.out.println("회원 탈퇴에 실패하였습니다. 이메일/비밀번호를 다시 확인해주세요.");
        } else {
            memberService.deactivate(attemptMemberId);
            System.out.println("회원 탈퇴에 성공하였습니다.");
        }
    }

    public void modifyMemberInfo() {
        System.out.println("개인정보 수정을 시작합니다. 수정할 회원의 정보를 입력해주세요.");
        Scanner sc = new Scanner(System.in);

        String email = MyUtil.checkInputText("이메일", "이메일을 입력해주세요: ");
        String password = MyUtil.checkInputText("비밀번호", "비밀번호를 입력해주세요: ");

        SignInDto dto = new SignInDto(email, password);
        Long attemptMemberId = memberService.checkPassword(dto);

        if(memberService.getMemberId(email) < 0 || attemptMemberId < 0) {
            System.out.println("이메일/비밀번호를 다시 확인해주세요.");
        } else {
            while(true) {
                System.out.println("1. 비밀번호 변경");
                System.out.println("2. 닉네임 변경");
                System.out.println("9. 수정 종료");
                System.out.print("원하는 작업을 선택하세요: ");

                final int input = sc.nextInt();
                sc.nextLine();

                String mPassword = "";
                String mNickname = "";

                switch (input) {
                    case 1:
                        mPassword = MyUtil.checkInputText("비밀번호", "변경할 비밀번호를 입력해주세요: ");
                        memberService.updateMember(attemptMemberId, mPassword, null);
                        System.out.println("비밀번호가 성공적으로 변경되었습니다.");
                        break;
                    case 2:
                        mNickname = MyUtil.checkInputText("닉네임", "변경할 닉네임을 입력해주세요: ");
                        memberService.updateMember(attemptMemberId, null, mNickname);
                        System.out.println("닉네임이 성공적으로 변경되었습니다.");
                        break;
                    case 9:
                        System.out.println("개인정보 수정을 종료합니다.");
                        return;
                    default:
                        System.out.println("잘못된 입력입니다.");
                }
            }
        }
    }

    public void toggleNotification() {
        System.out.println("알림 수신 여부를 변경합니다.");

        String email = MyUtil.checkInputText("이메일", "이메일을 입력해주세요: ");
        Long memberId = memberService.getMemberId(email);
        Boolean currentStatus = memberService.getNotificationStatus(memberId);

        if(memberService.getMemberId(email) < 0) {
            System.out.println("회원이 아닙니다.");
        } else if (memberService.getSignedInTime(memberId) == null) {
            System.out.println("현재 로그인 상태가 아닙니다. 로그인 후 진행해주세요.");
        } else {
            System.out.println("변경 전 알림 수신 상태: " + (currentStatus ? "ON" : "OFF"));
            Boolean newStatus = memberService.toggleNotification(memberId);
            System.out.println("변경 후 알림 수신 상태: " + (newStatus ? "ON" : "OFF"));
        }
    }
}
