package team.foodlog.backend.service.photo;

import java.net.URI;

public sealed interface PhotoContent {

    record RemoteUrl(URI url) implements PhotoContent {}

    record Binary(byte[] bytes, String contentType) implements PhotoContent {}

}
