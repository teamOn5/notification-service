package com.teamon5.livepick.notification.application.client;

import java.util.List;
import java.util.UUID;

public interface LiveReservationClient {

  List<UUID> findReservedUserIds(UUID liveId);
}
