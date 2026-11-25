package lucabarezzani.bandmanagementbe.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.StatService;
import lucabarezzani.bandmanagementbe.utils.AttendanceStatsFilter;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceStatsPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.StatsOverviewPayload;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;


@RestController 
@RequestMapping("/api/stats")
public class StatController {

    private StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public StatsOverviewPayload getOverview() {
        return statService.getOverview();
    }

    @GetMapping("/attendance")
    @PreAuthorize("hasRole('DIRECTOR')")
    public AttendanceStatsPayload getAttendanceStats(@Valid AttendanceStatsFilter asf) {
        return statService.getAttendanceStats(asf);
    }
    
    

}
