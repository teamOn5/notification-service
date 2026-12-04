CREATE TABLE IF NOT EXISTS notification_settings (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id CHAR(36) NOT NULL,
  all_enabled BIT NOT NULL,
  benefit_coupon_enabled BIT NOT NULL,
  shop_enabled BIT NOT NULL,
  live_enabled BIT NOT NULL,
  night_enabled BIT NOT NULL,
  marketing_consented_at DATETIME(6),
  night_consented_at DATETIME(6),
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_notification_settings_user_id (user_id)
);

INSERT INTO notification_settings
  (user_id, all_enabled, benefit_coupon_enabled, shop_enabled, live_enabled, night_enabled,
   marketing_consented_at, night_consented_at, updated_at)
VALUES
  ('11111111-1111-4111-8111-111111111111', 1, 0, 1, 1, 0,
   NULL, NULL, '2026-12-01 20:00:00'),
  ('22222222-2222-4222-8222-222222222222', 1, 1, 1, 1, 1,
   '2026-12-01 20:00:00', '2026-12-01 20:05:00', '2026-12-01 20:05:00'),
  ('33333333-3333-4333-8333-333333333333', 0, 0, 0, 1, 0,
   NULL, NULL, '2026-12-02 09:30:00');
