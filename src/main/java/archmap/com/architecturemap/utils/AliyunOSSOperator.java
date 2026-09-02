package archmap.com.architecturemap.utils;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.OSSClientBuilder;
import com.aliyun.sdk.service.oss2.credentials.CredentialsProvider;
import com.aliyun.sdk.service.oss2.credentials.EnvironmentVariableCredentialsProvider;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectResult;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Component
public class AliyunOSSOperator {
    @Autowired
    private AliyunOSSProperties aliyunOSSProperties;

    public String upload(byte[] content ,String originalFilename) throws Exception{
        String endpoint=aliyunOSSProperties.getEndpoint();
        String bucket=aliyunOSSProperties.getBucket();
        String region=aliyunOSSProperties.getRegion();

        CredentialsProvider provider=new EnvironmentVariableCredentialsProvider();
        String dir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));

        //create a new file name
        String newFileName = UUID.randomUUID() + originalFilename.substring(originalFilename.lastIndexOf("."));
        String objectName = dir + "/" + newFileName;

        OSSClientBuilder clientBuilder = OSSClient.newBuilder()
                .credentialsProvider(provider)
                .region(region);
        if (endpoint != null) {
            clientBuilder.endpoint(endpoint);
        }

        try (OSSClient client = clientBuilder.build()) {
            PutObjectResult result = client.putObject(PutObjectRequest.newBuilder()
                    .bucket(bucket)
                    .key(objectName)
                    .body(BinaryData.fromBytes(content))
                    .build());
            return endpoint.split("//")[0] + "//" + bucket + "." + endpoint.split("//")[1] + "/" + objectName;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
