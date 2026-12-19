package nextstep.member.infra;

import nextstep.member.domain.Member;
import nextstep.member.domain.MemberRepository;
import org.springframework.data.repository.Repository;

/**
 * 회원 저장소 포트의 Spring Data JPA 어댑터. 자바 문법상 인터페이스지만
 * 역할은 구현체다 — 선언만 하면 Spring Data가 구현을 만들어 포트를 충족시킨다.
 */
public interface JpaMemberRepository extends MemberRepository, Repository<Member, Long> {
}