package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoricalContext {
    private Integer id;
    private String historicalContext;
    private String year;
}
