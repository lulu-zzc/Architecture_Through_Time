package archmap.com.architecturemap.vo;

import archmap.com.architecturemap.pojo.Architecture;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchitectureSearchByUserVO {
    private Integer totPage;
    private Long totArch;
    private List<Architecture> architectures;
}
