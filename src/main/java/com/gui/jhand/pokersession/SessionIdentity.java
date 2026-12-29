package com.gui.jhand.pokersession;

import java.util.UUID;

public record SessionIdentity(UUID userId, String externalId, String heroName) {
}
