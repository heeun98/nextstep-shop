package nextstep.domain.member;

import lombok.Getter;

/** 회원. JPA에 의존하지 않는 순수 도메인 모델이다. */
@Getter
public class Member {

    private Long id;
    private final String name;
    private Grade grade;
    private final String cardNo;
    private final String email;

    public Member(Long id, String name, Grade grade, String cardNo, String email) {
        this.id = id;
        this.name = name;
        this.grade = grade;
        this.cardNo = cardNo;
        this.email = email;
    }

    public Member(String name, Grade grade, String cardNo, String email) {
        this(null, name, grade, cardNo, email);
    }

    public static Member join(String name) {
        return new Member(name, Grade.NORMAL, null, null);
    }

    public void changeGrade(Grade grade) {
        this.grade = grade;
    }

    public boolean isVip() {
        return grade.isVip();
    }
}
