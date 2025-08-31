package com.sse.sse.repository;

import com.sse.sse.aggregate.Member;
import com.sse.sse.aggregate.enums.MemberStatus;
import com.sse.sse.config.stream.MyObjectOutput;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class MemberRepository {
    private final ArrayList<Member> memberList = new ArrayList<>();
    private static final ConcurrentHashMap<Long, LocalDateTime> signedInMember = new ConcurrentHashMap<>();
    private final File file
            = new File("src/main/java/com/sse/sse/db/member.dat");


    public MemberRepository() {
        try {
            file.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        loadMembers();
    }

    private void loadMembers() {
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))){
            while (true) {
                memberList.add((Member) ois.readObject());
            }
        } catch (EOFException e) {
//            System.out.println("회원 정보 읽어오기 완료!");
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveMembers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
            for (Member member : memberList) {
                oos.writeObject(member);
            }
            oos.flush();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public ArrayList<Member> findAllMembers() {
        return memberList;
    }

    public Long getLastMemberId() {
        long result = 0;
        if (!memberList.isEmpty())
            result =  memberList.get(memberList.size() - 1).getId();

        return result;
    }

    public int signup(final Member newMember) {
        ObjectOutputStream oos = null;
        int result = 0;

        try {
            if(memberList.isEmpty()) {
                oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)));
            } else {
                oos = new MyObjectOutput(new BufferedOutputStream(new FileOutputStream(file, true)));
            }

            oos.writeObject(newMember);
            oos.flush();

            memberList.clear();
            loadMembers();
            result = 1;
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if(oos != null) oos.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return result;
    }

    public void putSignedInMember(final Long attemptMemberId) {
        signedInMember.put(attemptMemberId, LocalDateTime.now());
//        System.out.println(signedInMember);
    }

    public LocalDateTime getSignedInTime(final Long memberId) {
        return signedInMember.get(memberId);
    }

    public void removeSignedInMember(final Long memberId) {
        signedInMember.remove(memberId);
//        System.out.println(signedInMember);
    }

    public MemberStatus getMemberStatus(final Long memberId) {
        return memberList.stream()
                .filter(member -> member.getId().equals(memberId))
                .findFirst()
                .map(Member::getMemberStatus)
                .orElse(null);
    }

    public void deactivateMemberStatus(final Long attemptMemberId) {
        memberList.stream()
                .filter(member -> member.getId().equals(attemptMemberId))
                .findFirst()
                .ifPresent(member -> member.setMemberStatus(MemberStatus.DEACTIVE));
    }

    public void updateMember(Long memberId, String newPassword, String newNickname) {
        memberList.stream()
                .filter(member -> member.getId().equals(memberId))
                .findFirst()
                .ifPresent(member -> {
                    if(newPassword != null && !newPassword.isBlank()) {
                        member.setPassword(newPassword);
                    }
                    if(newNickname != null && !newNickname.isBlank()) {
                        member.setNickname(newNickname);
                    }
                });
        saveMembers();
    }

    public Boolean getNotificationStatus(Long memberId) {
        return memberList.stream()
                .filter(member -> member.getId().equals(memberId))
                .findFirst()
                .map(Member::isNotificationStatus)
                .orElse(null);
    }

    public Boolean toggleNotificationStatus(Long memberId) {
        return memberList.stream()
                .filter(member -> member.getId().equals(memberId))
                .findFirst()
                .map(member -> {
                    boolean current = member.isNotificationStatus();
                    member.setNotificationStatus(!current);
                    saveMembers();
                    return member.isNotificationStatus();
                })
                .orElse(false);
    }
}
