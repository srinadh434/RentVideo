
package com.crio.rentvideo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VideoResponse {

    private Long id;
    private String title;
    private String director;
    private String genre;
    private boolean available;
}
