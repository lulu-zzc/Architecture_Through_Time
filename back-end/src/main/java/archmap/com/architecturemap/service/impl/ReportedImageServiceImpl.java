package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.ReportedImageMapper;
import archmap.com.architecturemap.pojo.ReportedImage;
import archmap.com.architecturemap.service.ReportedImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReportedImageServiceImpl implements ReportedImageService {
    @Autowired
    private ReportedImageMapper reportedImageMapper;

    @Override
    public void report(ReportedImage reportedImage) {
        reportedImage.setReportTime(LocalDateTime.now());
        reportedImageMapper.report(reportedImage);
    }
}
