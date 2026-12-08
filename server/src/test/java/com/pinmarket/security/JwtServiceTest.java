package com.pinmarket.security;
import static org.assertj.core.api.Assertions.*;import com.pinmarket.domain.User;import org.junit.jupiter.api.Test;
class JwtServiceTest {
 private final JwtService jwt=new JwtService("0123456789abcdef0123456789abcdef",60000);
 @Test void issuesAndValidatesSubject(){assertThat(jwt.subject(jwt.issue(new User("Customer","customer@example.test","hash")))).isNotBlank();}
 @Test void rejectsTamperedToken(){String token=jwt.issue(new User("Customer","customer@example.test","hash"));assertThatThrownBy(()->jwt.subject(token+"x")).isInstanceOf(RuntimeException.class);}
 @Test void rejectsShortSecret(){assertThatThrownBy(()->new JwtService("short",60000)).isInstanceOf(IllegalStateException.class);}
}
