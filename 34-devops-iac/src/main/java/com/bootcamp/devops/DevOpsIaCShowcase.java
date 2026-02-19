package com.bootcamp.devops;

/**
 * ============================================================================
 * DEVOPS & INFRASTRUCTURE AS CODE - Senior Developer Bootcamp
 * ============================================================================
 *
 * İÇİNDEKİLER:
 * 1. Infrastructure as Code (IaC) Principles
 * 2. Terraform Deep Dive
 * 3. Docker Best Practices
 * 4. Helm Charts & Kubernetes Packaging
 * 5. GitOps & ArgoCD
 * 6. Deployment Strategies
 * 7. Secrets Management
 * 8. Platform Engineering
 * ============================================================================
 */
public class DevOpsIaCShowcase {

    // ========================================================================
    // 1. INFRASTRUCTURE AS CODE (IaC) PRINCIPLES
    // ========================================================================
    static void iacPrinciples() {
        System.out.println("=== 1. IaC Principles ===\n");

        System.out.println("""
              IaC PRENSİPLERİ:
              1. DECLARATIVE > Imperative
                 → "Ne istiyorum" vs "Nasıl yapılacak"
              
              2. VERSION CONTROLLED
                 → Git'te tüm altyapı tanımı
                 → PR review ile değişiklik
              
              3. IDEMPOTENT
                 → Aynı kodu N kere çalıştır = aynı sonuç
              
              4. IMMUTABLE INFRASTRUCTURE
                 → Sunucuyu değiştirme, yenisini oluştur
                 → Snowflake server problemi çözülür
              
              5. SELF-DOCUMENTING
                 → Altyapı tanımı = dokümantasyon
              
              IaC ARAÇLARI:
              ┌───────────────────┬──────────────┬──────────────────────────┐
              │ Araç              │ Yaklaşım     │ Kullanım                 │
              ├───────────────────┼──────────────┼──────────────────────────┤
              │ Terraform         │ Declarative  │ Multi-cloud provisioning │
              │ Pulumi            │ Programmatic │ IaC with real languages  │
              │ CloudFormation    │ Declarative  │ AWS-specific             │
              │ Ansible           │ Procedural   │ Configuration management │
              │ Crossplane        │ K8s-native   │ Cloud resources as K8s   │
              └───────────────────┴──────────────┴──────────────────────────┘
              """);
    }

    // ========================================================================
    // 2. TERRAFORM DEEP DIVE
    // ========================================================================
    static void terraformDeepDive() {
        System.out.println("=== 2. Terraform Deep Dive ===\n");

        System.out.println("""
              TERRAFORM WORKFLOW:
              ┌────────┐    ┌────────┐    ┌─────────┐    ┌──────────┐
              │ Write  │ →  │ Plan   │ →  │ Apply   │ →  │ Destroy  │
              │ (.tf)  │    │ (diff) │    │ (create)│    │ (cleanup)│
              └────────┘    └────────┘    └─────────┘    └──────────┘
              
              TERRAFORM BEST PRACTICES:
              
              1. STATE MANAGEMENT:
              terraform {
                backend "s3" {
                  bucket         = "my-tf-state"
                  key            = "prod/terraform.tfstate"
                  region         = "eu-west-1"
                  dynamodb_table = "tf-locks"     # State locking!
                  encrypt        = true
                }
              }
              
              2. MODULE YAPISI:
              modules/
              ├── networking/
              │   ├── main.tf
              │   ├── variables.tf
              │   └── outputs.tf
              ├── database/
              │   ├── main.tf
              │   ├── variables.tf
              │   └── outputs.tf
              └── application/
                  ├── main.tf
                  ├── variables.tf
                  └── outputs.tf
              
              environments/
              ├── dev/
              │   └── main.tf      # module "app" { source = "../../modules/..." }
              ├── staging/
              │   └── main.tf
              └── prod/
                  └── main.tf
              
              3. TERRAFORM ÖRNEK:
              resource "aws_ecs_service" "api" {
                name            = "api-service"
                cluster         = aws_ecs_cluster.main.id
                task_definition = aws_ecs_task_definition.api.arn
                desired_count   = var.api_instance_count
                
                load_balancer {
                  target_group_arn = aws_lb_target_group.api.arn
                  container_name   = "api"
                  container_port   = 8080
                }
                
                lifecycle {
                  create_before_destroy = true
                }
              }
              
              ⚠️ YAYGININ HATALAR:
              ❌ State dosyasını Git'e commit etme
              ❌ Manual console değişiklikleri (state drift)
              ❌ terraform apply -auto-approve (production'da!)
              ✅ terraform plan her zaman review et
              ✅ State locking ile concurrent apply'ı önle
              """);
    }

    // ========================================================================
    // 3. DOCKER BEST PRACTICES
    // ========================================================================
    static void dockerBestPractices() {
        System.out.println("=== 3. Docker Best Practices ===\n");

        System.out.println("""
              MULTI-STAGE DOCKERFILE (Java):
              
              # Stage 1: Build
              FROM eclipse-temurin:21-jdk AS builder
              WORKDIR /app
              COPY pom.xml .
              RUN mvn dependency:go-offline    # Layer cache!
              COPY src ./src
              RUN mvn package -DskipTests
              
              # Stage 2: Runtime
              FROM eclipse-temurin:21-jre-alpine
              
              # Security: non-root user
              RUN addgroup -S app && adduser -S app -G app
              USER app
              
              WORKDIR /app
              COPY --from=builder /app/target/*.jar app.jar
              
              # Health check
              HEALTHCHECK --interval=30s --timeout=3s \\
                CMD wget -qO- http://localhost:8080/actuator/health || exit 1
              
              EXPOSE 8080
              ENTRYPOINT ["java", \\
                "-XX:+UseContainerSupport", \\
                "-XX:MaxRAMPercentage=75.0", \\
                "-jar", "app.jar"]
              
              DOCKERFILE BEST PRACTICES:
              ✅ Multi-stage build (küçük image)
              ✅ .dockerignore kullan
              ✅ Non-root user
              ✅ COPY önce pom.xml (dependency cache)
              ✅ Specific tag kullan (alpine:3.19, NOT :latest)
              ✅ HEALTHCHECK tanımla
              ✅ JVM container flags (-XX:+UseContainerSupport)
              ❌ Root olarak çalıştırma
              ❌ Secrets'ı image'a gömme
              ❌ :latest tag kullanma
              
              IMAGE BOYUT OPTİMİZASYONU:
              ┌──────────────────────┬──────────┐
              │ Base Image           │ Boyut    │
              ├──────────────────────┼──────────┤
              │ ubuntu               │ ~77MB    │
              │ eclipse-temurin:21   │ ~325MB   │
              │ eclipse-temurin:21-jre│ ~215MB  │
              │ eclipse-temurin:21-jre-alpine│~155MB│
              │ distroless           │ ~100MB   │
              │ GraalVM native image │ ~30-80MB │
              └──────────────────────┴──────────┘
              """);
    }

    // ========================================================================
    // 4. GITOPS & ARGOCD
    // ========================================================================
    static void gitopsArgocd() {
        System.out.println("=== 4. GitOps & ArgoCD ===\n");

        System.out.println("""
              GITOPS PRENSİPLERİ:
              
              1. Git = Single Source of Truth
                 → Tüm desired state Git'te
              
              2. Declarative
                 → Kubernetes manifests / Helm charts
              
              3. Automated Reconciliation
                 → Git ile cluster arasında sürekli sync
              
              4. Pull-based Deployment
                 → Agent cluster'dan Git'i çeker (push değil!)
              
              ARGOCD WORKFLOW:
              ┌──────────┐  push  ┌──────────┐  watch  ┌──────────┐
              │ Developer│ ─────→ │   Git    │ ←────── │  ArgoCD  │
              └──────────┘        │ (configs)│         │  Agent   │
                                  └──────────┘         └────┬─────┘
                                                            │ sync
                                                       ┌────▼─────┐
                                                       │ K8s      │
                                                       │ Cluster  │
                                                       └──────────┘
              
              → Git'teki manifest = Cluster'daki durum
              → Drift detection: Cluster'da manual değişiklik → alert
              → Self-healing: Otomatik düzeltme
              
              REPO YAPISI:
              gitops-repo/
              ├── apps/
              │   ├── api-service/
              │   │   ├── base/
              │   │   │   ├── deployment.yaml
              │   │   │   ├── service.yaml
              │   │   │   └── kustomization.yaml
              │   │   └── overlays/
              │   │       ├── dev/
              │   │       ├── staging/
              │   │       └── prod/
              │   └── worker-service/
              │       └── ...
              └── infrastructure/
                  ├── cert-manager/
                  ├── ingress-nginx/
                  └── monitoring/
              
              ARGOCD APPLICATION:
              apiVersion: argoproj.io/v1alpha1
              kind: Application
              metadata:
                name: api-service
              spec:
                project: default
                source:
                  repoURL: https://github.com/org/gitops-repo
                  path: apps/api-service/overlays/prod
                  targetRevision: main
                destination:
                  server: https://kubernetes.default.svc
                  namespace: production
                syncPolicy:
                  automated:
                    prune: true
                    selfHeal: true
              """);
    }

    // ========================================================================
    // 5. DEPLOYMENT STRATEGIES
    // ========================================================================
    static void deploymentStrategies() {
        System.out.println("=== 5. Deployment Strategies ===\n");

        System.out.println("""
              ┌──────────────────┬───────────────────────────────────────────┐
              │ Strategy         │ Açıklama                                 │
              ├──────────────────┼───────────────────────────────────────────┤
              │ Rolling Update   │ Pod'ları kademeli değiştir (K8s default) │
              │                  │ → Zero downtime, rollback yavaş          │
              ├──────────────────┼───────────────────────────────────────────┤
              │ Blue-Green       │ 2 ortam: Blue (current) + Green (new)   │
              │                  │ → Traffic switch ile anında geçiş        │
              │                  │ → Hızlı rollback, çift kaynak maliyeti  │
              ├──────────────────┼───────────────────────────────────────────┤
              │ Canary           │ Yeni versiyona %5 → %25 → %100 trafik  │
              │                  │ → Metric'lere göre kademeli artış        │
              │                  │ → Argo Rollouts, Flagger                │
              ├──────────────────┼───────────────────────────────────────────┤
              │ A/B Testing      │ Feature flag ile segment bazlı          │
              │                  │ → Business metric bazlı karar           │
              ├──────────────────┼───────────────────────────────────────────┤
              │ Shadow/Mirror    │ Trafiği kopyala, yeni versiyona gönder  │
              │                  │ → Response karşılaştırma, risk yok      │
              └──────────────────┴───────────────────────────────────────────┘
              
              CANARY DEPLOYMENT:
              ┌────────────────────────────────────────────────┐
              │                Load Balancer                    │
              │            ╱                    ╲               │
              │     95% traffic              5% traffic         │
              │     ┌─────────┐             ┌─────────┐        │
              │     │ v1.0    │             │ v1.1    │        │
              │     │ (stable)│             │ (canary)│        │
              │     │ 9 pods  │             │ 1 pod   │        │
              │     └─────────┘             └─────────┘        │
              │                                                │
              │  Metrics OK? → %25 → %50 → %100 (promote)     │
              │  Metrics BAD? → Rollback to v1.0               │
              └────────────────────────────────────────────────┘
              """);
    }

    // ========================================================================
    // 6. SECRETS MANAGEMENT
    // ========================================================================
    static void secretsManagement() {
        System.out.println("=== 6. Secrets Management ===\n");

        System.out.println("""
              SECRETS MANAGEMENT:
              ❌ YAPMAYIN:
              • Secrets'ı Git'e commit etme!
              • Environment variable'da plaintext
              • Dockerfile'a gömme
              • application.yml'da hardcode
              
              ✅ BEST PRACTICES:
              ┌──────────────────────┬──────────────────────────────────┐
              │ Araç                 │ Kullanım                        │
              ├──────────────────────┼──────────────────────────────────┤
              │ HashiCorp Vault      │ Dynamic secrets, rotation       │
              │ AWS Secrets Manager  │ AWS-native, auto-rotation       │
              │ K8s External Secrets │ Vault/AWS → K8s Secret sync     │
              │ Sealed Secrets       │ Encrypted secrets in Git        │
              │ SOPS                 │ Encrypted files in Git          │
              │ .env + .gitignore    │ Local development               │
              └──────────────────────┴──────────────────────────────────┘
              
              VAULT PATTERN:
              ┌──────────┐   auth   ┌──────────┐
              │ App      │ ──────→  │ Vault    │
              │ (init)   │ ←──────  │          │
              │          │ lease +  │ Dynamic  │
              │          │ secret   │ Secrets  │
              └──────────┘         └──────────┘
              
              → App başlarken Vault'tan credentials al
              → Credentials otomatik rotate et
              → Lease expire olunca yenile
              → Audit log tut
              
              KUBERNETES SEALED SECRETS:
              # Encrypt locally
              kubeseal --format=yaml < secret.yaml > sealed-secret.yaml
              
              # sealed-secret.yaml Git'e commit edilebilir!
              # Cluster'daki SealedSecret controller decrypt eder
              """);
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   DEVOPS & INFRASTRUCTURE AS CODE                   ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        iacPrinciples();
        terraformDeepDive();
        dockerBestPractices();
        gitopsArgocd();
        deploymentStrategies();
        secretsManagement();
    }
}

