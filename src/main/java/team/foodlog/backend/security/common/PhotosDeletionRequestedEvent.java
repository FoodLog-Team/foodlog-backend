package team.foodlog.backend.security.common;

import java.util.List;

public record PhotosDeletionRequestedEvent(List<String> photoPaths) {}
