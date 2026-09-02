package archmap.com.architecturemap.vo;

import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.pojo.SavedArchitecture;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SavedArchitectureSearchByUserVO {
    private Integer totPage;
    private Long totSavedArch;
    private List<SavedArchitecture> savedArchitectures;
}
