
package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewsFestivalStatsResponse {
    private Long totalNewsPosted;
    private Long totalFestivalsPosted;
    private Long expiredFestivals;
    private Long upcomingFestivals;
}