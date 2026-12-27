package nextstep.member.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.common.BusinessRuleException;

import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** 회원. 도메인 모델이 영속성 모델을 겸한다 — 두 요구가 갈라지면 그때 분리한다. */
@Entity
@Table(name = "member")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    private String cardNo;

    private String email;

    @Getter(AccessLevel.NONE)
    @Embedded
    private Point points = Point.zero();

    public Member(String name, Grade grade, String cardNo, String email) {
        this.name = name;
        this.grade = grade;
        this.cardNo = cardNo;
        this.email = email;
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

    public Point points() {
        return points;
    }

    public void earn(Point point) {
        this.points = points.plus(point);
    }

    public void use(Point point) {
        if (points.isLessThan(point)) {
            throw new BusinessRuleException("보유 포인트보다 많이 사용할 수 없습니다.");
        }
        this.points = points.minus(point);
    }
}
