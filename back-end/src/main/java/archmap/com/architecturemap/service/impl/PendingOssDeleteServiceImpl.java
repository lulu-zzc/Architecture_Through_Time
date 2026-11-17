package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.PendingOssDeleteMapper;
import archmap.com.architecturemap.service.PendingOssDeleteService;
import archmap.com.architecturemap.utils.AliyunOSSOperator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PendingOssDeleteServiceImpl implements PendingOssDeleteService {
    @Autowired
    private PendingOssDeleteMapper mapper;
    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

    @Override
    public boolean tryDelete(Integer idGallery) {
        String imageUrl = mapper.findImageUrl(idGallery);
        if (imageUrl == null) return true;
        if (mapper.countOtherReferences(imageUrl) > 0) return false;
        try {
            aliyunOSSOperator.deleteOwnUpload(imageUrl);
            mapper.deleteJob(idGallery);
            return true;
        } catch (Exception e) {
            log.warn("OSS deletion failed; galleryId={}", idGallery, e);
            return false;
        }
    }

    @Scheduled(initialDelay = 60_000, fixedDelay = 60_000)
    public void retryPendingDeletes() {
        for (Integer idGallery : mapper.findPendingIds()) {
            tryDelete(idGallery);
        }
    }
}
