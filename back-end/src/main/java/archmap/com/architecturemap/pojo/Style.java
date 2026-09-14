package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Style {
    private Integer id;
    private String name;
    private String color;
    private String borderImage;
    private Integer styleOrder;
}
