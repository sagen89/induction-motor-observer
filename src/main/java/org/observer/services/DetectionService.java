package org.observer.services;

import org.observer.dto.detection.DetectionResponse;

public interface DetectionService {

    DetectionResponse getResponse();

    boolean initializeDetectionServices(int id, String baseUrl);

}
