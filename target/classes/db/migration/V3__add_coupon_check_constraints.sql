ALTER TABLE coupons.coupon
    ADD CONSTRAINT chk_max_usages_positive CHECK (max_usages > 0),
    ADD CONSTRAINT chk_current_usages_non_negative CHECK (current_usages >= 0),
    ADD CONSTRAINT chk_current_usages_within_limit CHECK (current_usages <= max_usages);