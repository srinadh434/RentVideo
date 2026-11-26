
package com.crio.rentvideo.service;

import com.crio.rentvideo.dto.VideoRequest;
import com.crio.rentvideo.dto.VideoResponse;
import com.crio.rentvideo.entity.Video;
import com.crio.rentvideo.exception.ResourceNotFoundException;
import com.crio.rentvideo.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VideoService {

    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    @Transactional
    public VideoResponse createVideo(VideoRequest request) {

        Video video = Video.builder()
                .title(request.getTitle())
                .director(request.getDirector())
                .genre(request.getGenre())
                .available(true)
                .build();

        return mapToResponse(videoRepository.save(video));
    }

    @Transactional
    public VideoResponse updateVideo(Long id, VideoRequest request) {

        Video video = videoRepository.findById(id)
                .orElseThrow(() ->
                                new ResourceNotFoundException("Video not found with id: " + id));
        video.setTitle(request.getTitle());
        video.setDirector(request.getDirector());
        video.setGenre(request.getGenre());

        return mapToResponse(videoRepository.save(video));
    }

    @Transactional
    public void deleteVideo(Long id) {

        Video video = videoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Video not found with id: " + id));

        videoRepository.delete(video);
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> getAllVideos() {

        return videoRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private VideoResponse mapToResponse(Video video) {

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDirector(),
                video.getGenre(),
                video.isAvailable()
        );
    }

    public VideoResponse getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Video not found"));

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDirector(),
                video.getGenre(),
                video.isAvailable()
        );
    }
}
