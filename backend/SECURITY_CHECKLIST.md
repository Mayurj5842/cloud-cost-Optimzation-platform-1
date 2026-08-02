# Security & Production Checklist

## Pre-Deployment Security Review

### JWT & Authentication
- [ ] Change JWT secret from default in `application.yml`
  ```yaml
  jwt:
    secret: "your-production-secret-key-at-least-64-chars-long"
  ```
- [ ] Verify JWT expiration is reasonable (default: 1 day)
- [ ] Enable HTTPS for all API endpoints
- [ ] Add refresh token mechanism for long-lived sessions
- [ ] Implement rate limiting on auth endpoints to prevent brute force
- [ ] Add audit logging for login attempts

### Database Security
- [ ] Change default PostgreSQL password from `postgres` to strong password
  ```yaml
  spring:
    datasource:
      username: cloudcostai_user
      password: "${DB_PASSWORD}"  # Use environment variables
  ```
- [ ] Use environment variables for all credentials (not hardcoded)
- [ ] Enable PostgreSQL SSL connections for production
- [ ] Restrict database user permissions (create dedicated user with limited roles)
- [ ] Enable database auditing and access logging
- [ ] Regular database backups configured

### Spring Security
- [ ] Verify CORS configuration is restrictive:
  ```java
  @CrossOrigin(origins = "https://yourdomain.com")  // Not localhost!
  ```
- [ ] CSRF disabled only for stateless APIs (already done)
- [ ] Session timeout configured appropriately
- [ ] SQL injection prevention (Spring Data JPA prevents this)
- [ ] XSS protection headers enabled

### API Security
- [ ] All endpoints use @CrossOrigin with explicit domains
- [ ] API versioning strategy planned (/api/v1/dashboard)
- [ ] Request validation on all inputs
- [ ] Response filtering to avoid exposing sensitive data
- [ ] Error messages don't leak system details
- [ ] API documentation updated with security notes

### Data Privacy
- [ ] No credentials stored in database (all hashed or encrypted)
- [ ] No sensitive data in logs
- [ ] GDPR compliance reviewed (if applicable)
- [ ] Data retention policy implemented
- [ ] Encryption at rest for sensitive tables

### Frontend Security
- [ ] JWT token stored securely (not in localStorage for production)
  - Consider: sessionStorage or cookies with HttpOnly flag
- [ ] No sensitive data in React state or props
- [ ] Content Security Policy (CSP) headers configured
- [ ] Dependencies regularly updated
- [ ] No hardcoded API keys or credentials in code

### Deployment Security
- [ ] Environment variables configured for all environments
- [ ] Secrets not committed to git (.env in .gitignore)
- [ ] Docker image scanned for vulnerabilities
- [ ] Network policies restrict access (firewalls, security groups)
- [ ] VPN access for database from app servers only
- [ ] Monitoring and alerting configured
- [ ] Incident response plan documented

### API Rate Limiting
Add Spring Boot RateLimiter:
```xml
<dependency>
  <groupId>io.github.bucket4j</groupId>
  <artifactId>bucket4j-core</artifactId>
</dependency>
```

### Dependency Vulnerabilities
```bash
# Check for known vulnerabilities in dependencies
mvn dependency-check:check
```

### HTTPS Configuration
```yaml
server:
  ssl:
    key-store: classpath:keystore.p12
    key-store-password: ${KEYSTORE_PASSWORD}
    key-store-type: PKCS12
```

### Logging Strategy
```yaml
logging:
  level:
    root: WARN
    com.cloudcostai: INFO
    org.springframework.security: DEBUG  # Only in development
  
  file:
    name: logs/application.log
    max-size: 10MB
    max-history: 10
```

### Database Backup Plan
```bash
# Regular backups (daily)
pgbackup=cloudcostai_$(date +%Y%m%d).sql
pg_dump -h localhost -U cloudcostai_user cloudcostai > "$pgbackup"
gzip "$pgbackup"
# Upload to S3 or backup service
```

### Monitoring & Alerting
Set up alerts for:
- [ ] High error rate (>1% of requests fail)
- [ ] Slow response time (>1000ms)
- [ ] Database connection pool exhaustion
- [ ] Disk space running low
- [ ] Multiple failed login attempts from same IP
- [ ] Unusual API access patterns

### Testing Security
- [ ] Unit tests for authentication logic
- [ ] Integration tests for authorization
- [ ] OWASP Top 10 vulnerability tests
- [ ] SQL injection testing
- [ ] XSS payload testing
- [ ] CSRF token validation tests

---

## Production Environment Variables

Create `.env.production` (not version controlled):

```bash
# Database
DB_URL=jdbc:postgresql://db-prod.internal:5432/cloudcostai
DB_USER=cloudcostai_prod
DB_PASSWORD=<strong-password>

# JWT
JWT_SECRET=<64-char-random-string>
JWT_EXPIRATION_MS=3600000

# AWS (when integrating real AWS SDK)
AWS_ACCESS_KEY_ID=<key>
AWS_SECRET_ACCESS_KEY=<secret>
AWS_REGION=us-east-1

# SSL
KEYSTORE_PASSWORD=<keystore-password>

# Monitoring
LOG_LEVEL=INFO
MONITORING_ENABLED=true
```

Load in application-prod.yml:
```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate  # NEVER auto-create in production!

jwt:
  secret: ${JWT_SECRET}
  expiration-ms: ${JWT_EXPIRATION_MS}
```

---

## Deployment Strategies

### Docker Deployment
Build image:
```bash
docker build -t cloudcostai:1.0 .
```

Run with security options:
```bash
docker run -d \
  --name cloudcostai-api \
  --restart unless-stopped \
  --network app-network \
  -e DB_PASSWORD=${DB_PASSWORD} \
  -e JWT_SECRET=${JWT_SECRET} \
  -p 8080:8080 \
  --read-only \
  --cap-drop=ALL \
  cloudcostai:1.0
```

### Kubernetes Deployment
Use Secrets and ConfigMaps:
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: cloudcostai-secrets
type: Opaque
stringData:
  db-password: ${DB_PASSWORD}
  jwt-secret: ${JWT_SECRET}
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: cloudcostai-api
spec:
  template:
    spec:
      containers:
      - name: api
        image: cloudcostai:1.0
        env:
        - name: DB_PASSWORD
          valueFrom:
            secretKeyRef:
              name: cloudcostai-secrets
              key: db-password
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: cloudcostai-secrets
              key: jwt-secret
```

---

## Compliance Checklist

### OWASP Top 10 (2021)
- [ ] A01: Broken Access Control - JWT authorization in place
- [ ] A02: Cryptographic Failures - HTTPS enabled, sensitive data encrypted
- [ ] A03: Injection - Spring Data JPA prevents SQL injection
- [ ] A04: Insecure Design - Followed Spring Security best practices
- [ ] A05: Security Misconfiguration - Environment-based config
- [ ] A06: Vulnerable Components - Dependency scanning enabled
- [ ] A07: Authentication Failures - Strong JWT implementation
- [ ] A08: CORS Misconfiguration - Explicit CORS origins
- [ ] A09: Logging Failures - Audit logging implemented
- [ ] A10: SSRF - Input validation on all endpoints

### GDPR (if handling EU customers)
- [ ] Data consent recorded
- [ ] Right to deletion implemented
- [ ] Data portability endpoint available
- [ ] Privacy policy accessible
- [ ] Data breach notification plan

### SOC 2 Type II
- [ ] Access controls documented
- [ ] Change management process
- [ ] Incident response plan
- [ ] Regular penetration testing
- [ ] Audit logs retained 90+ days

---

## Incident Response Plan

### Security Breach Detected
1. [ ] Immediately revoke all active JWT tokens
2. [ ] Force password reset for all users
3. [ ] Review access logs for suspicious activity
4. [ ] Notify affected users within 24 hours
5. [ ] Call incident response team
6. [ ] Document timeline and actions taken

### Compromised API Key
1. [ ] Immediately regenerate all credentials
2. [ ] Rotate AWS credentials if compromised
3. [ ] Review CloudTrail logs for unauthorized access
4. [ ] Deploy updated configuration

### Database Breach
1. [ ] Take affected database offline
2. [ ] Restore from clean backup
3. [ ] Audit all database access logs
4. [ ] Reset all database credentials
5. [ ] Implement additional monitoring

---

## Regular Maintenance Schedule

### Weekly
- [ ] Review application logs for errors
- [ ] Check disk space on database server
- [ ] Monitor API response times

### Monthly
- [ ] Dependency vulnerability scan
- [ ] Database performance analysis
- [ ] Review access logs for anomalies
- [ ] Backup integrity verification

### Quarterly
- [ ] Security audit/penetration testing
- [ ] Update Spring Boot and dependencies
- [ ] Review and update security policies
- [ ] Incident response drill

### Annually
- [ ] Complete security assessment
- [ ] Compliance audit (GDPR, SOC 2, etc.)
- [ ] Disaster recovery drill
- [ ] Architecture review and optimization

---

## Security Testing Commands

### Dependency Check
```bash
mvn dependency-check:check
```

### OWASP ZAP Scan
```bash
docker run -t owasp/zap2docker-stable zap-baseline.py \
  -t http://localhost:8080
```

### SQLMap (SQL Injection Testing)
```bash
sqlmap -u "http://localhost:8080/api/dashboard" \
  --headers="Authorization: Bearer TOKEN" \
  --dbs
```

### Load Testing
```bash
# Using Apache JMeter
jmeter -n -t test_plan.jmx -l results.csv -e -o report
```

---

## After-Deployment Verification

Run these checks immediately after production deployment:

```bash
# 1. Verify API is responding
curl -H "Authorization: Bearer TEST_TOKEN" \
  https://api.yourdomain.com/api/dashboard

# 2. Check SSL certificate
openssl s_client -connect api.yourdomain.com:443 \
  -servername api.yourdomain.com

# 3. Verify headers are secure
curl -I https://api.yourdomain.com/api/dashboard | grep -E "Strict-Transport|X-Frame|X-Content"

# 4. Check CORS configuration
curl -H "Origin: https://yourdomain.com" \
  -H "Access-Control-Request-Method: GET" \
  -H "Access-Control-Request-Headers: Authorization" \
  -X OPTIONS https://api.yourdomain.com/api/dashboard

# 5. Database connectivity
psql -h prod-db.internal -U user -d cloudcostai -c "SELECT 1"

# 6. Check logs for errors
docker logs cloudcostai-api | tail -100
```

---

## Security Best Practices Summary

✅ **DO:**
- Use environment variables for all secrets
- Enable HTTPS/TLS for all connections
- Implement rate limiting on auth endpoints
- Log all authentication attempts
- Keep dependencies updated
- Use strong JWT secrets (64+ characters)
- Implement CORS with explicit origins
- Use parameterized queries (Spring Data JPA does this)
- Regular backups tested for restoration
- Monitor and alert on suspicious activity

❌ **DON'T:**
- Commit credentials to git
- Use default passwords
- Log sensitive data
- Trust client-side validation only
- Enable SQL error messages in responses
- Use hardcoded secrets in code
- Skip database backups
- Ignore dependency vulnerabilities
- Store plain text passwords
- Use HTTP for authentication

---

## References

- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [OWASP Top 10 2021](https://owasp.org/Top10/)
- [Spring Security Best Practices](https://spring.io/blog/2022/02/21/spring-security-without-the-web-servlet-deprecated)
- [PostgreSQL Security](https://www.postgresql.org/docs/current/sql-grant.html)
- [AWS IAM Best Practices](https://aws.amazon.com/iam/best-practices/)
- [GDPR Compliance Guide](https://gdpr-info.eu/)

---

**Last Updated:** 2024
**Review Schedule:** Annually or when significant changes made
