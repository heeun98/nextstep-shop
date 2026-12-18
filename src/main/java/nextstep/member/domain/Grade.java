package nextstep.member.domain;

/** 회원 등급. */
public enum Grade {
    NORMAL,
    GOLD,
    VIP;

    public boolean isVip() {
        return this == VIP;
    }
}
