package com.fleet.websocket;

import com.fleet.dto.*;
import com.fleet.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class LocationWebSocketController {

    private final VehicleService vehicleService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/location.update")
    public void updateLocation(@Payload LocationUpdateRequest request) {
        try {
            VehicleDto vehicle = vehicleService.updateLocation(
                    request.getVehicleId(), request.getLatitude(), request.getLongitude());
            messagingTemplate.convertAndSend("/topic/vehicles/location", vehicle);
        } catch (Exception e) {
            log.error("Error updating location: {}", e.getMessage());
        }
    }
}
