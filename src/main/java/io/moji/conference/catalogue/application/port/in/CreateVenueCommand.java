package io.moji.conference.catalogue.application.port.in;

public record CreateVenueCommand(String name, String city, int capacity) {

}
