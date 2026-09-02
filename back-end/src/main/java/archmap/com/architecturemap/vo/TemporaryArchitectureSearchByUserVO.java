package archmap.com.architecturemap.vo;

import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.pojo.TemporaryArchitecture;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemporaryArchitectureSearchByUserVO {
    private Integer totPage;
    private Long totTempArch;
    private List<TemporaryArchitecture> temporaryArchitectures;
}
