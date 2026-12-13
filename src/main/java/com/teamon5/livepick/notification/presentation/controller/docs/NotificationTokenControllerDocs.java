package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.auth.AuthUser;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenListItemResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "알림 토큰", description = "회원의 푸시·이메일 토큰 API")
public interface NotificationTokenControllerDocs {

  @Operation(summary = "내 토큰 목록 조회",
      description = "로그인 회원의 푸시·이메일 토큰을 등록 순서대로 반환한다. 토큰 원본 값은 응답에 포함하지 "
          + "않는다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "토큰 목록 조회 성공 (토큰이 없으면 빈 배열)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<List<NotificationTokenListItemResponse>>> getTokens(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user);

  @Operation(summary = "푸시 토큰 등록",
      description = "로그인 회원의 푸시 토큰을 등록한다. 같은 토큰이 이미 있으면 소유자와 기기명을 "
          + "갱신하고 ACTIVE 상태로 되돌린다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
          description = "새 토큰 등록"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "기존 토큰 갱신"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "토큰 누락 또는 길이 초과"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationTokenResponse>> registerToken(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      NotificationTokenRegisterRequest request);

  @Operation(summary = "토큰 비활성화",
      description = "내 토큰을 INACTIVE로 바꾼다. 푸시·이메일 모두 가능하며 이미 비활성이어도 성공한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "비활성화 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "다른 회원의 토큰"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "토큰 없음")
  })
  ResponseEntity<ApiResponse<Void>> deactivateToken(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "토큰 ID") UUID tokenId);

  @Operation(summary = "토큰 활성화",
      description = "내 토큰을 ACTIVE로 되돌리고 실패 이력을 초기화한다. 푸시·이메일 모두 가능하며 이미 "
          + "활성이어도 성공한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "활성화 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "다른 회원의 토큰"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "토큰 없음")
  })
  ResponseEntity<ApiResponse<Void>> activateToken(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "토큰 ID") UUID tokenId);

  @Operation(summary = "토큰 삭제",
      description = "내 푸시 토큰을 DB에서 삭제한다. 이메일 토큰은 삭제할 수 없고 비활성화만 가능하다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "삭제 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "다른 회원의 토큰이거나 이메일 토큰"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "토큰 없음")
  })
  ResponseEntity<ApiResponse<Void>> deleteToken(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "토큰 ID") UUID tokenId);
}
