package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Architecture {
    private Integer id;
    private String name;
    private Integer year;
    private Integer style;
    private Double longitude;
    private Double latitude;

    private String location;
    private String summary;
    private String height;
    private String constructionPeriod;
    private Integer visitorStatus;
    private Integer preservationStatus;
    private String preservationCondition;
    private String famousFor;
    private String mainImage;
    private Integer uploaderId;

    private List<Influence> influenceList;
    private List<HistoricalContext> historicalContextList;
    private List<Gallery> galleryList;
    private List<Achievement> achievementList;

    private List<Architecture> relatedByStyle;
    private List<Architecture> relatedByYear;
    private List<Architecture> relatedByLocation;
    private List<Architecture> relatedByFeature;

    private List<Comment> commentList;

    private User uploader;


}
