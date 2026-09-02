package archmap.com.architecturemap.vo;

import archmap.com.architecturemap.pojo.Comment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentSearchByUserVO {
    private Integer totPage;
    private Long totComment;
    private List<Comment> comments;
}
