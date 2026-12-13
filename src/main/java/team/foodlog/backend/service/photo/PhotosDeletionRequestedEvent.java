package team.foodlog.backend.service.photo;

import java.util.List;

public record PhotosDeletionRequestedEvent(List<String> photoPaths) {}
