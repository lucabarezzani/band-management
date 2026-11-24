package lucabarezzani.bandmanagementbe.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.StatService;
import lucabarezzani.bandmanagementbe.utils.AttendanceStatsFilter;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceStatsPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.StatsOverviewPayload;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;


@RestController 
@RequestMapping("/api/stats")
public class StatController {

    private StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping("/overview")
    public StatsOverviewPayload getOverview() {
        return statService.getOverview();
    }

    @GetMapping("/attendance")
    public AttendanceStatsPayload getAttendanceStats(@Valid AttendanceStatsFilter asf) {
        return statService.getAttendanceStats(asf);
    }
    
    

}
