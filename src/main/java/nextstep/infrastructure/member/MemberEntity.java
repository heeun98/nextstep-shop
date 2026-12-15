package nextstep.infrastructure.member;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import nextstep.domain.member.Grade;
import nextstep.domain.member.Member;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** 회원 영속성 모델. member 테이블과의 매핑만 담당한다. */
@Entity
@Table(name = "member")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    private String cardNo;

    private String email;

    private MemberEntity(Long id, String name, Grade grade, String cardNo, String email) {
        this.id = id;
        this.name = name;
        this.grade = grade;
        this.cardNo = cardNo;
        this.email = email;
    }

    static MemberEntity from(Member member) {
        return new MemberEntity(member.getId(), member.getName(), member.getGrade(), member.getCardNo(), member.getEmail());
    }

    Member toDomain() {
        return new Member(id, name, grade, cardNo, email);
    }
}
