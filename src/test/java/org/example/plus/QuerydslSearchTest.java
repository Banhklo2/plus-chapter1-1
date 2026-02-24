package org.example.plus;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.transaction.Transactional;
import org.example.plus.common.entity.Comment;
import org.example.plus.common.entity.Post;
import org.example.plus.common.entity.User;
import org.example.plus.common.enums.UserRoleEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.example.plus.common.entity.QComment.comment;
import static org.example.plus.common.entity.QPost.post;
import static org.example.plus.common.entity.QUser.user;

@SpringBootTest
@Transactional
public class QuerydslSearchTest {

    @Autowired
    JPAQueryFactory queryFactory;

    @Test
    @DisplayName("NORMAL 사용자 중 gmail.com 이메일을 가진 사용자 조회")
    void test_case01(){
        List<User> result = queryFactory
                .selectFrom(user)
                .where(
                        user.roleEnum.eq(UserRoleEnum.NORMAL),
                        user.email.endsWith("gmail.com")
                )
                .fetch();

        // 앨리스 (alice@gmail.com)
        // 찰리 (charlie@gmail.com)

        System.out.println("검색완료");
    }

    @Test
    @DisplayName("사용자 이름 오름차순, ID 내림차순 정렬 후 3명만 조회")
    void test_case02(){
        List<User> result = queryFactory
                .selectFrom(user)
                .orderBy(user.username.asc(), user.id.desc())
                .limit(3) // 3명만 조회
                .offset(1) // (2.밥)부터 조회
                .fetch();

        // 관리자
        // 밥
        // 앨리스

        System.out.println("검색완료");

        // offset은 시작위치
        // limit은 몇개 가져올것인지
        // 1. 관리자
        // 2. 밥
        // 3. 앨리스
        // 4. 찰리
    }

    @Test
    @DisplayName("“여행” 키워드가 포함된 게시글(Post) 조회")
    void test_case03(){
        List<Post> result = queryFactory
                .selectFrom(post)
                .where(post.content.contains("여행"))
                .fetch();

        // 후쿠오카 여행 후기  (작성자: 앨리스)

        System.out.println("검색완료");
    }

    @Test
    @DisplayName("ADMIN 사용자 또는 이름에 “밥”이 포함된 사용자 조회")
    void test_case04(){
        List<User> result = queryFactory
                .selectFrom(user)
                .where(
                        user.roleEnum.eq(UserRoleEnum.ADMIN)
                                .or(user.username.contains("밥"))
                )
                .fetch();

        // 관리자 (ADMIN)
        // 밥 (NORMAL)

        System.out.println("검색완료");
    }

    @Test
    @DisplayName("“앨리스”가 작성한 게시글(Post) 조회")
    void test_case05(){
        List<Post> result = queryFactory
                .selectFrom(post)
                .join(post.user, user).fetchJoin() // 엔티티를 엔티티끼리 연결
                .where(user.username.eq("앨리스"))
                .fetch();

        // 후쿠오카 여행 후기
        // 조호바루 맛집 탐방
        // 싱가포르 출퇴근 일상

        System.out.println("검색완료");
    }

    @Test
    @DisplayName("\"리제로 3기 감상평\" 게시글의 모든 댓글 조회")
    void test_case06(){
        List<Comment> comments = queryFactory
                .selectFrom(comment)
                .join(comment.post, post)
                .where(post.content.eq("리제로 3기 감상평"))
                .fetch();

        //리제로 명작이죠

        System.out.println("검색완료");
    }

    @Test
    @DisplayName("게시글 목록을 5개씩 조회 (2페이지: 6~10번 게시글)")
    void test_case07(){
        List<Post> page2 = queryFactory
                .selectFrom(post)
                .orderBy(post.id.asc())
                .offset(5)
                .limit(5)
                .fetch();

        // 6. QueryDSL 실무 적용기
        // 7. JPA 성능 튜닝 방법
        // 8. Docker로 배포 환경 만들기
        // 9. 리제로 3기 감상평
        // 10. 롤체 시즌10 덱 분석

        System.out.println("검색완료");
    }
}
