package nextstep.domain.member;

/** 회원 등급. */
public enum Grade {
    NORMAL,
    GOLD,
    VIP;

    public boolean isVip() {
        return this == VIP;
    }
}
