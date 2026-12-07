package com.example.bookit.booking;

import com.example.bookit.common.BusinessRuleException;
import com.example.bookit.config.AppProperties;
import com.example.bookit.space.Space;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.stereotype.Component;
@Component
public class BookingRules {
    private final Clock clock;

    private final AppProperties.Booking config;

    public BookingRules(Clock clock,AppProperties.Booking config){
        this.clock=clock;
        this.config=config;
    }
    public void validate(Space space,Instant start ,Instant end,int attendees){
        if(!end.isAfter(start)){
            throw new BusinessRuleException("End time must be after start time");
        }
        if(!start.isAfter(clock.instant())){
            throw new BusinessRuleException("Booking time start in the future");
        }

        Duration length=Duration.between(start,end);
        if(length.compareTo(config.maxDuration())>0){
            throw new BusinessRuleException("Bookings can be at most" + config.maxDuration().toMinutes() + "minutes long");
        }

        ZoneId zoneId=config.zone();
        ZonedDateTime localStart=start.atZone(zoneId);
        ZonedDateTime localEnd=end.atZone(zoneId);
        if(!isOnSlotBoundary(localStart) || !isOnSlotBoundary(localEnd)){
            throw new BusinessRuleException("Start and end time must be on" +config.slotMinutes()+"minute boundaries (e.g. 10:00,10:30");
        }
        LocalTime open =LocalTime.of(config.openHour(),0);
        LocalTime close =LocalTime.of(config.closeHour(),0);
        boolean sameDay = localStart.toLocalDate().equals(localEnd.toLocalDate());
        if (!sameDay || localStart.toLocalTime().isBefore(open) || localEnd.toLocalTime().isAfter(close)) {
            throw new BusinessRuleException("Bookings must be between " + open + " and " + close + " (" + zoneId + ") on a single day");
        }

        // 6. Check space capacity
        if (attendees > space.getCapacity()) {
            throw new BusinessRuleException(space.getName() + " fits " + space.getCapacity() + " people, not " + attendees);
        }
        
    }

    private boolean isOnSlotBoundary(ZonedDateTime time){
        return time.getSecond() == 0 && time.getNano() == 0 && time.getMinute() % config.slotMinutes() ==0;
    }
}
