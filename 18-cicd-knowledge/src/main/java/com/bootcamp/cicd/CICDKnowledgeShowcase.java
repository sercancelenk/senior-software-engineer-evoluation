package com.bootcamp.cicd;

/**
 * ============================================================================
 * CI/CD KNOWLEDGE - Senior Developer Bootcamp
 * ============================================================================
 *
 * CI (Continuous Integration):
 * - Her commit'te otomatik build & test
 * - Kod kalite kontrolleri (SonarQube, Checkstyle)
 * - Dependency vulnerability scanning
 * - Docker image build
 *
 * CD (Continuous Delivery / Deployment):
 * - Otomatik deployment pipeline
 * - Environment promotion (dev → staging → prod)
 * - Deployment strategies
 * - Rollback mekanizması
 *
 * DEPLOYMENT STRATEGIES:
 * ┌──────────────────┬──────────────────────────────────────────────┐
 * │ Strategy         │ Açıklama                                    │
 * ├──────────────────┼──────────────────────────────────────────────┤
 * │ Rolling Update   │ Kademeli güncelleme, zero-downtime          │
 * │ Blue-Green       │ İki ortam, anında geçiş                    │
 * │ Canary           │ Küçük % traffic ile test                   │
 * │ A/B Testing      │ Feature bazlı kullanıcı yönlendirme        │
 * │ Shadow/Mirror    │ Prod traffic kopyası ile test              │
 * │ Recreate         │ Eski sürümü kaldır, yenisini deploy et    │
 * └──────────────────┴──────────────────────────────────────────────┘
 *
 * PIPELINE STAGES:
 * ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌──────────┐    ┌─────────┐
 * │  Code   │ →  │  Build  │ →  │  Test   │ →  │ Quality  │ →  │ Deploy  │
 * │  Push   │    │ Compile │    │ Unit    │    │ Sonar    │    │ Staging │
 * │         │    │ Package │    │ Integ.  │    │ Security │    │ Prod    │
 * └─────────┘    └─────────┘    └─────────┘    └──────────┘    └─────────┘
 *
 * ============================================================================
 */
public class CICDKnowledgeShowcase {

    public static void main(String[] args) {
        System.out.println("=== CI/CD Knowledge ===\n");

        System.out.println("""
              ═══════════════════════════════════════════════════════════════
              GITHUB ACTIONS PIPELINE ÖRNEĞİ (.github/workflows/ci.yml):
              ═══════════════════════════════════════════════════════════════
              
              name: CI/CD Pipeline
              on:
                push:
                  branches: [main, develop]
                pull_request:
                  branches: [main]
              
              jobs:
                build:
                  runs-on: ubuntu-latest
                  steps:
                    - uses: actions/checkout@v4
                    - uses: actions/setup-java@v4
                      with:
                        java-version: '21'
                        distribution: 'temurin'
                        cache: maven
              
                    - name: Build
                      run: mvn clean compile -B
              
                    - name: Unit Tests
                      run: mvn test -B
              
                    - name: Integration Tests
                      run: mvn verify -P integration-tests -B
              
                    - name: Code Quality (SonarQube)
                      run: mvn sonar:sonar -Dsonar.host.url=$SONAR_URL
              
                    - name: Security Scan
                      run: mvn dependency-check:check
              
                    - name: Build Docker Image
                      run: |
                        docker build -t myapp:${{ github.sha }} .
                        docker push registry/myapp:${{ github.sha }}
              
                deploy-staging:
                  needs: build
                  if: github.ref == 'refs/heads/develop'
                  runs-on: ubuntu-latest
                  steps:
                    - name: Deploy to Staging
                      run: |
                        kubectl set image deployment/myapp \\
                          myapp=registry/myapp:${{ github.sha }}
              
                deploy-production:
                  needs: build
                  if: github.ref == 'refs/heads/main'
                  runs-on: ubuntu-latest
                  environment: production  # Manuel approval
                  steps:
                    - name: Canary Deploy (10%% traffic)
                      run: |
                        kubectl apply -f k8s/canary-deployment.yaml
                    - name: Monitor (5 min)
                      run: sleep 300
                    - name: Full Rollout
                      run: |
                        kubectl set image deployment/myapp \\
                          myapp=registry/myapp:${{ github.sha }}
              
              ═══════════════════════════════════════════════════════════════
              DOCKERFILE (Multi-stage build):
              ═══════════════════════════════════════════════════════════════
              
              # Stage 1: Build
              FROM eclipse-temurin:21-jdk AS builder
              WORKDIR /app
              COPY pom.xml .
              COPY src ./src
              RUN mvn clean package -DskipTests -B
              
              # Stage 2: Runtime (minimal image)
              FROM eclipse-temurin:21-jre-alpine
              WORKDIR /app
              
              # Non-root user (security!)
              RUN addgroup -S appgroup && adduser -S appuser -G appgroup
              USER appuser
              
              COPY --from=builder /app/target/*.jar app.jar
              
              EXPOSE 8080
              HEALTHCHECK --interval=30s --timeout=3s \\
                CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1
              
              ENTRYPOINT ["java", "-XX:+UseContainerSupport", \\
                          "-XX:MaxRAMPercentage=75.0", \\
                          "-jar", "app.jar"]
              
              ═══════════════════════════════════════════════════════════════
              GIT BRANCHING STRATEJİLERİ:
              ═══════════════════════════════════════════════════════════════
              
              1. GITFLOW:
                 main ─────────────────●──────────────●─────→
                                      ↑              ↑
                 develop ──●────●────●──────●────●────→
                           ↑   ↑    ↑      ↑
                 feature/  ──●──  ──●──  ──●──
                 hotfix/                        ──●──→ main
              
              2. TRUNK-BASED (önerilen):
                 main ──●──●──●──●──●──●──●──→
                        ↑  ↑  ↑     ↑  ↑
                 short  ●  ●  ●     ●  ●
                 lived
                 branches
              
              3. GITHUB FLOW:
                 main ────────●───────────●──────→
                              ↑           ↑
                 feature/xxx ──●──●──PR──●
              
              ═══════════════════════════════════════════════════════════════
              CI/CD BEST PRACTICES:
              ═══════════════════════════════════════════════════════════════
              
              ✅ Build once, deploy everywhere (aynı artifact)
              ✅ Environment-specific config (env vars, ConfigMap)
              ✅ Automated testing at every stage
              ✅ Infrastructure as Code (Terraform, Pulumi)
              ✅ Immutable infrastructure (yeni deploy, eski öldür)
              ✅ Feature flags (LaunchDarkly, Unleash)
              ✅ Database migration in pipeline (Flyway)
              ✅ Smoke tests after deployment
              ✅ Automated rollback on failure
              ✅ Secrets management (Vault, AWS Secrets Manager)
              """);
    }
}

