package io.moji.conference.catalogue.application.port.in.command;

public record CreateVenueCommand(String name, String city, int capacity) {

}
