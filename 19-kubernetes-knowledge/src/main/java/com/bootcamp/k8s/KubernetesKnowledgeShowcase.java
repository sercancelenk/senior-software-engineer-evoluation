package com.bootcamp.k8s;

/**
 * ============================================================================
 * KUBERNETES KNOWLEDGE - Senior Developer Bootcamp
 * ============================================================================
 *
 * Kubernetes (K8s) bir container orchestration platformudur.
 * Senior developer'ın bilmesi gereken K8s kavramları:
 *
 * CORE CONCEPTS:
 * ┌──────────────────────────────────────────────────────────────────┐
 * │ Pod         : En küçük deploy birimi (1+ container)             │
 * │ Deployment  : Pod'ların yaşam döngüsünü yönetir               │
 * │ Service     : Pod'lara network erişimi sağlar                  │
 * │ Ingress     : Dışarıdan gelen HTTP trafiğini yönlendirir       │
 * │ ConfigMap   : Konfigürasyon verileri                           │
 * │ Secret      : Hassas veriler (şifreler, token'lar)             │
 * │ Namespace   : Kaynak izolasyonu                                │
 * │ PVC         : Persistent Volume Claim (kalıcı depolama)        │
 * │ HPA         : Horizontal Pod Autoscaler                        │
 * │ Job/CronJob : Tek seferlik / zamanlanmış görevler              │
 * └──────────────────────────────────────────────────────────────────┘
 * ============================================================================
 */
public class KubernetesKnowledgeShowcase {

    public static void main(String[] args) {
        System.out.println("=== Kubernetes Knowledge ===\n");

        System.out.println("""
              ═══════════════════════════════════════════════════════════════
              K8S DEPLOYMENT YAML ÖRNEĞİ:
              ═══════════════════════════════════════════════════════════════
              
              apiVersion: apps/v1
              kind: Deployment
              metadata:
                name: order-service
                labels:
                  app: order-service
                  version: v1
              spec:
                replicas: 3
                selector:
                  matchLabels:
                    app: order-service
                strategy:
                  type: RollingUpdate
                  rollingUpdate:
                    maxSurge: 1           # Max 1 fazla pod
                    maxUnavailable: 0     # 0 unavailable (zero-downtime)
                template:
                  metadata:
                    labels:
                      app: order-service
                  spec:
                    containers:
                    - name: order-service
                      image: registry/order-service:v1.2.3
                      ports:
                      - containerPort: 8080
                      
                      # Resource limits (çok önemli!)
                      resources:
                        requests:
                          cpu: "250m"       # 0.25 CPU
                          memory: "512Mi"
                        limits:
                          cpu: "500m"       # 0.5 CPU
                          memory: "1Gi"
                      
                      # Health checks
                      livenessProbe:        # Pod sağlık kontrolü
                        httpGet:
                          path: /actuator/health/liveness
                          port: 8080
                        initialDelaySeconds: 30
                        periodSeconds: 10
                        failureThreshold: 3
                      
                      readinessProbe:       # Traffic almaya hazır mı?
                        httpGet:
                          path: /actuator/health/readiness
                          port: 8080
                        initialDelaySeconds: 15
                        periodSeconds: 5
                      
                      startupProbe:         # Başlangıç kontrolü
                        httpGet:
                          path: /actuator/health
                          port: 8080
                        failureThreshold: 30
                        periodSeconds: 10
                      
                      # Environment variables
                      env:
                      - name: SPRING_PROFILES_ACTIVE
                        value: "production"
                      - name: DB_PASSWORD
                        valueFrom:
                          secretKeyRef:
                            name: db-credentials
                            key: password
                      
                      # Volume mounts
                      volumeMounts:
                      - name: config
                        mountPath: /config
                    
                    volumes:
                    - name: config
                      configMap:
                        name: order-service-config
              
              ═══════════════════════════════════════════════════════════════
              K8S SERVICE:
              ═══════════════════════════════════════════════════════════════
              
              apiVersion: v1
              kind: Service
              metadata:
                name: order-service
              spec:
                selector:
                  app: order-service
                ports:
                - port: 80
                  targetPort: 8080
                type: ClusterIP          # Internal only
              
              # Service Types:
              # ClusterIP  : Cluster içi erişim (default)
              # NodePort   : Her node'da port açar
              # LoadBalancer: Cloud LB oluşturur
              # ExternalName: DNS alias
              
              ═══════════════════════════════════════════════════════════════
              INGRESS (HTTP routing):
              ═══════════════════════════════════════════════════════════════
              
              apiVersion: networking.k8s.io/v1
              kind: Ingress
              metadata:
                name: api-ingress
                annotations:
                  nginx.ingress.kubernetes.io/rate-limit: "100"
              spec:
                rules:
                - host: api.myapp.com
                  http:
                    paths:
                    - path: /api/orders
                      pathType: Prefix
                      backend:
                        service:
                          name: order-service
                          port:
                            number: 80
                    - path: /api/users
                      pathType: Prefix
                      backend:
                        service:
                          name: user-service
                          port:
                            number: 80
              
              ═══════════════════════════════════════════════════════════════
              HPA (Horizontal Pod Autoscaler):
              ═══════════════════════════════════════════════════════════════
              
              apiVersion: autoscaling/v2
              kind: HorizontalPodAutoscaler
              metadata:
                name: order-service-hpa
              spec:
                scaleTargetRef:
                  apiVersion: apps/v1
                  kind: Deployment
                  name: order-service
                minReplicas: 2
                maxReplicas: 10
                metrics:
                - type: Resource
                  resource:
                    name: cpu
                    target:
                      type: Utilization
                      averageUtilization: 70   # CPU %70'e ulaşınca scale
                - type: Resource
                  resource:
                    name: memory
                    target:
                      type: Utilization
                      averageUtilization: 80
              
              ═══════════════════════════════════════════════════════════════
              ÖNEMLİ KUBECTL KOMUTLARI:
              ═══════════════════════════════════════════════════════════════
              
              # Pod'ları listele
              kubectl get pods -n my-namespace
              
              # Pod loglarını gör
              kubectl logs -f pod-name --tail=100
              
              # Pod'a bağlan
              kubectl exec -it pod-name -- /bin/sh
              
              # Deployment güncelle
              kubectl set image deployment/myapp myapp=image:v2
              
              # Rollback
              kubectl rollout undo deployment/myapp
              
              # Rollout status
              kubectl rollout status deployment/myapp
              
              # Scale
              kubectl scale deployment/myapp --replicas=5
              
              # Resource usage
              kubectl top pods
              kubectl top nodes
              
              # Describe (debug)
              kubectl describe pod pod-name
              
              # Port forward (local debug)
              kubectl port-forward pod-name 8080:8080
              
              ═══════════════════════════════════════════════════════════════
              K8S BEST PRACTICES:
              ═══════════════════════════════════════════════════════════════
              
              ✅ Resource requests & limits her container'da
              ✅ Liveness + Readiness + Startup probes
              ✅ Non-root container user
              ✅ Read-only root filesystem
              ✅ Network policies (zero trust)
              ✅ Pod disruption budgets
              ✅ Namespace isolation
              ✅ Secrets encryption at rest
              ✅ RBAC for service accounts
              ✅ Helm charts for templating
              ✅ GitOps (ArgoCD, Flux)
              ✅ Service mesh (Istio, Linkerd) for advanced traffic mgmt
              """);
    }
}

