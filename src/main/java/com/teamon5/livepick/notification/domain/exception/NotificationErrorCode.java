package com.teamon5.livepick.notification.domain.exception;

import com.msa.common.core.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum NotificationErrorCode implements ErrorCode {
  INVALID_NOTIFICATION_TEMPLATE(HttpStatus.BAD_REQUEST, "NOTI4000", "알림 템플릿 값이 올바르지 않습니다."),
  INVALID_NOTIFICATION_TOKEN(HttpStatus.BAD_REQUEST, "NOTI4001", "알림 토큰 값이 올바르지 않습니다."),
  INVALID_NOTIFICATION_SETTING(HttpStatus.BAD_REQUEST, "NOTI4002", "알림 설정 값이 올바르지 않습니다."),
  UNSUPPORTED_CHANNEL_TYPE(HttpStatus.BAD_REQUEST, "NOTI4003", "지원하지 않는 알림 채널입니다."),
  INVALID_NOTIFICATION(HttpStatus.BAD_REQUEST, "NOTI4004", "알림 값이 올바르지 않습니다."),
  INVALID_NOTIFICATION_DELIVERY(HttpStatus.BAD_REQUEST, "NOTI4005", "알림 발송 값이 올바르지 않습니다."),
  EMPTY_NOTIFICATION_SETTING_UPDATE(HttpStatus.BAD_REQUEST, "NOTI4006", "변경할 알림 설정이 없습니다."),
  NIGHT_REQUIRES_BENEFIT_COUPON(
      HttpStatus.BAD_REQUEST, "NOTI4007", "야간 알림은 혜택·쿠폰 알림 동의 후 켤 수 있습니다."),
  UNSUPPORTED_CATEGORY(HttpStatus.BAD_REQUEST, "NOTI4008", "지원하지 않는 카테고리입니다."),
  IMMUTABLE_NOTIFICATION_TEMPLATE_TYPE_CHANNEL(
      HttpStatus.BAD_REQUEST, "NOTI4009", "알림 타입과 채널은 수정할 수 없습니다."),
  INACTIVE_NOTIFICATION_TEMPLATE(HttpStatus.BAD_REQUEST, "NOTI40010", "사용 중지된 템플릿은 발송할 수 없습니다."),
  NOTIFICATION_TEMPLATE_VARIABLE_MISSING(HttpStatus.BAD_REQUEST, "NOTI40011", "템플릿 변수 값이 없습니다."),
  NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "NOTI4040", "알림을 찾을 수 없습니다."),
  NOTIFICATION_TEMPLATE_FORBIDDEN(HttpStatus.FORBIDDEN, "NOTI4030", "관리자만 사용할 수 있습니다."),
  NOTIFICATION_ADMIN_FORBIDDEN(HttpStatus.FORBIDDEN, "NOTI4033", "관리자만 사용할 수 있습니다."),
  NOTIFICATION_TOKEN_FORBIDDEN(HttpStatus.FORBIDDEN, "NOTI4031", "내 기기 토큰만 변경할 수 있습니다."),
  NOTIFICATION_TOKEN_DELETE_FORBIDDEN(
      HttpStatus.FORBIDDEN, "NOTI4032", "푸시 토큰만 삭제할 수 있습니다. 이메일 토큰은 비활성화하세요."),
  NOTIFICATION_TOKEN_NOT_FOUND(HttpStatus.NOT_FOUND, "NOTI4041", "토큰을 찾을 수 없습니다."),
  NOTIFICATION_TEMPLATE_NOT_FOUND(HttpStatus.NOT_FOUND, "NOTI4042", "템플릿을 찾을 수 없습니다."),
  DUPLICATE_NOTIFICATION_TEMPLATE(HttpStatus.CONFLICT, "NOTI4090", "이미 등록된 알림 타입·채널입니다.");

  private final HttpStatus status;
  private final String code;
  private final String message;

  NotificationErrorCode(HttpStatus status, String code, String message) {
    this.status = status;
    this.code = code;
    this.message = message;
  }

  @Override
  public HttpStatus status() {
    return status;
  }

  @Override
  public String code() {
    return code;
  }

  @Override
  public String message() {
    return message;
  }
}
