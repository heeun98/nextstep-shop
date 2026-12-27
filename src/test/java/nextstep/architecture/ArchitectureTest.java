package nextstep.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * 말과 문서로 정한 아키텍처 결정을 테스트로 박제한다.
 * 규칙의 근거는 docs/ddd/context-map.md와 decision-log를 따른다.
 */
@AnalyzeClasses(packages = "nextstep", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    // ── 컨텍스트 방향: 화살표는 한쪽으로만 ──────────────────────────

    @ArchTest
    static final ArchRule member는_다른_컨텍스트를_모른다 =
            noClasses().that().resideInAPackage("nextstep.member..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "nextstep.order..", "nextstep.coupon..", "nextstep.product..")
                    .because("회원은 주문·쿠폰·상품이 없어도 혼자 설 수 있어야 한다 (order → member 단방향)");

    @ArchTest
    static final ArchRule product는_다른_컨텍스트를_모른다 =
            noClasses().that().resideInAPackage("nextstep.product..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "nextstep.order..", "nextstep.coupon..", "nextstep.member..")
                    .because("상품은 누가 사 가는지 모른다");

    @ArchTest
    static final ArchRule coupon은_member까지만_안다 =
            noClasses().that().resideInAPackage("nextstep.coupon..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "nextstep.order..", "nextstep.product..")
                    .because("쿠폰은 사용 조건 판정에 등급(member)만 필요하다");

    // ── 레이어 방향: domain ← application ← ui ──────────────────────

    @ArchTest
    static final ArchRule domain은_바깥_레이어를_모른다 =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..application..", "..ui..", "..infra..")
                    .because("도메인 규칙은 유스케이스·웹·영속 기술 없이 성립해야 한다");

    @ArchTest
    static final ArchRule application은_ui를_모른다 =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAPackage("..ui..")
                    .because("유스케이스는 HTTP 요청·응답의 모양을 몰라야 한다");

    // ── DIP: 저장소 포트는 도메인이 소유하고, 어댑터는 아무도 모른다 ──

    @ArchTest
    static final ArchRule infra는_아무도_import하지_않는다 =
            noClasses().that().resideOutsideOfPackage("..infra..")
                    .should().dependOnClassesThat().resideInAPackage("..infra..")
                    .because("infra 어댑터는 도메인 포트(Repository 인터페이스) 뒤에 숨는다 — DIP 결정");
}