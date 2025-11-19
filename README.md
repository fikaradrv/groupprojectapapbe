# Insurance Rental Backend - Tugas Individu APAP 2306203873
## Tutorial 9 - CI/CD & Kubernetes Deployment
### Pertanyaan

#### 1. Masukan bukti screenshot bahwa kalian sudah berhasil melakukan deploy Sidating BE1, BE2 dan FE, serta BE dan FE Tugas Individu. Untuk sidating, masukan screenshot seperti homepage pada jadwal Tes, Test2 dn Test3 di halaman 39. Untuk TI masukan screenshot untuk BE tampilkan salah satu request (bebas yang mana saja) pada bruno/postman menghasilkan response yang valid, pastikan juga url nya ada pada screenshot dan untuk FE tampilkan screenshot halaman sudah dapat diakses dengan url hasil deployment, pastikan url nya ada pada screenshot.

**Jawaban :**

**Test BE-1**

**Test 1 – Login di BE-1**

![SS Test 1 BE-1](https://i.imgur.com/DucPdLp.png)

**Test 2 – Get Post**

![SS Test 2 BE-1](https://i.imgur.com/Pw2PL0K.png)


**Test BE-2**
**Test 1: Login BE-2**

![SS Test 1 BE-2](https://i.imgur.com/U21F8wR.png)

**Test 2: Akses Profile**

![SS Test 2 BE-2](https://i.imgur.com/q46roXQ.png)

**Test 3: Akses Profile menggunakan token dari be1**

![SS Test 2 BE-2](https://i.imgur.com/IVyTUyG.png)

**Test FE**
![SS Test FE](https://i.imgur.com/ZywNihU.png)

**Test BE Tugas Individu**
![SS Test FE](https://i.imgur.com/fSue4eo.png)

**Test FE Tugas Individu**
![SS Test FE](https://i.imgur.com/OLbitgn.png)


#### 2. Buatlah gambar pipeline CI/CD kalian sendiri, sesuai dengan yang kalian lakukan pada deployment Tugas Individunya. berikan informasi untuk setiap stage, dan deskripsi singkatnya!

**Jawaban :**

```mermaid
flowchart LR
    A[Push ke branch feat/praktikum-9] --> B[Runner GitLab]
    B --> C{Stage Build}
    C --> C1["BE: Gradle build & bundle jar<br>ref: insurance-be/.gitlab-ci yml"]
    C --> C2["FE: npm ci + vite build<br>ref: insurance-fe/.gitlab-ci yml"]
    C --> D{Stage Docker Push}
    D --> D1["Build image tag \$CI_COMMIT_SHORT_SHA"]
    D1 --> D2["Push ke Docker Hub<br>login via secret"]
    D2 --> E{Stage Deploy}
    E --> E1[Generate ConfigMap & Secret BE]
    E1 --> E2[Sed tag ke manifest & SCP ke EC2]
    E2 --> E3[k3s kubectl apply + rollout status]
```

- Semua pipeline dijalankan pada branch `feat/praktikum-9` agar konsisten dengan konfigurasi GitLab.
- Stage build menghasilkan artefak: backend membuat `app.jar` beserta manifest K8s, frontend meneruskan `dist/`.
- Stage docker push membangun image berbasis Dockerfile FE/BE dan men-tag dengan `CI_COMMIT_SHORT_SHA`.
- Stage deploy menyiapkan ConfigMap/Secret runtime, menyalin berkas ke EC2 lewat SSH, lalu menerapkan `kubectl` pada cluster k3s dan memantau `rollout status` untuk memastikan pod baru siap.

#### 3. Buatlah gambar pipeline CI/CD Improvement, yang menggambarkan pipeline yang lebih complete dan terstruktur dibandingkan pipeline yang sekarang kalian terapkan (jika kalian bisa melakukan perbaikan apa yang akan kalian tambahkan/perbaiki dari pipeline yang telah digunakan sebelumnya), berikan juga penjelasan struktur terkait improvement yang kalian lakukan!

**Jawaban :**

```mermaid
flowchart LR
    A[Commit/Merge Request] --> B[Stage Validate]
    B --> B1[Lint + unit test FE/BE]
    B --> B2[SAST / dependency audit]
    B1 --> C[Stage Build Artefak]
    B2 --> C
    C --> C1[Gradle/Vite build outputs]
    C1 --> D[Stage Containerize]
    D --> D1[Docker build + SBOM]
    D1 --> D2[Container image scan]
    D2 --> E[Stage Deploy Staging]
    E --> E1[kubectl apply namespace staging]
    E1 --> E2[Smoke test otomatis]
    E2 --> F{Manual approval}
    F --> G[Stage Deploy Production]
    G --> G1[k3s apply + rollout check]
    G1 --> H[Stage Observability]
    H --> H1[Push log/metrics + notifikasi]
```

Peningkatan yang diusulkan:
- **Validate stage** menahan build jika lint/unit test atau SAST gagal, sehingga bug tidak masuk ke proses mahal berikutnya.
- **Containerize** menambahkan pembuatan SBOM serta security scan agar image memenuhi standar compliance.
- **Deployment berlapis**: otomatis ke staging (namespace berbeda) dan menjalankan smoke test, kemudian butuh approval sebelum produksi untuk memenuhi prinsip separation of duties.
- **Observability** mengirim notifikasi (mis. Slack/Webhook) dan mengarsipkan log/metrics Traefik/k3s sehingga regresi dapat dilacak cepat.

#### 4. Pada EC2 instance yang kalian gunakan, kalian diperintahkan untuk mengaitkan dengan Elastic IP. Mengapa demikian? Lalu apa yang terjadi jika kalian tidak mengaitkan instance dengan Elastic IP?

**Jawaban :**

- Elastic IP mempertahankan alamat publik EC2 walaupun instance di-stop/start atau direboot. Pipeline GitLab mengandalkan alamat tersebut untuk `ssh $EC2_USER@$EC2_HOST` saat mentransfer manifest dan menjalankan `kubectl`.
- Tanpa Elastic IP, AWS akan memberikan public IP baru setelah reboot. Efeknya domain `2306203873-be.hafizmuh.site` harus diperbarui, pipeline gagal login SSH, dan pengguna tidak bisa mengakses aplikasi hingga DNS propagate — downtime yang seharusnya dapat dihindari.

#### 5. Apa perbedaan utama dari penggunaan Docker dan Kubernetes pada praktikum ini?

- Docker berperan sebagai alat packaging dan runtime unit tunggal. Contohnya, backend membangun image lewat Dockerfile sebelum di-push pada stage `docker-push`, sedangkan `docker-compose.yml` menyediakan database PostgreSQL lokal untuk pengembangan.
- Kubernetes (k3s) menjadi orchestrator: `deployment.yaml` menjaga replika dan environment variable, `service.yaml` memberi virtual IP stabil (ClusterIP), dan `ingress.yaml` via Traefik mem-publish host `2306203873-be.hafizmuh.site`. Ia juga memberikan self-healing serta rolling update yang tidak tersedia pada Docker standalone.

#### 6. Dari keseluruhan pipeline yang dibuat, menurutmu proses mana yang paling penting dan mengapa?

- Tahap paling kritikal adalah **Deploy** karena di situlah image baru benar-benar dijalankan pada cluster produksi. Langkah ini mencakup generasi ConfigMap/Secret, penggantian tag image di manifest, copy berkas ke EC2, dan `kubectl rollout status`.
- Tanpa keberhasilan deploy, artefak build dan image yang sudah dipush tidak pernah digunakan oleh pengguna. Karena itu, validasi di tahap ini menjadi single source of truth keberhasilan rilis.

#### 7. Pada konfigurasi kubernetes, sebenarnya kalian menggunakan 5 file konfigurasi 3 pada repository, folder k8s dan 2 (secret.yaml & config.yaml) dibuat pada .gitlab-ci.yml. Buatkan penjelasan kegunaan dari kelima file tersebut!

**Jawaban :**

1. `k8s/deployment.yaml` – mendefinisikan Pod backend (image `fikaradhrevi/insurance-be:REPLACE_ME_TAG`, port 8082) dan cara mengambil environment variable dari ConfigMap/Secret.
2. `k8s/service.yaml` – membuat `insurance-be-service` bertipe ClusterIP yang memetakan port internal 81 ke containerPort 8082, sehingga Ingress dapat merutekan trafik.
3. `k8s/ingress.yaml` – menginstruksikan Traefik agar host `2306203873-be.hafizmuh.site` meneruskan request HTTP ke `insurance-be-service`.
4. `configmap.yaml` – digenerate di pipeline untuk menyimpan konfigurasi non-rahasia (`DATABASE_URL_PROD`, `DATABASE_USERNAME`). Dapat diubah tanpa rebuild image.
5. `secret.yaml` – juga dibuat dinamis; menyimpan `DATABASE_PASSWORD` dan `CORS_ALLOWED_ORIGINS` sebagai data sensitif yang hanya diekspos lewat `valueFrom.secretKeyRef`.

#### 8. Tanpa kalian sadari konfigurasi yang sudah kalian lakukan baik untuk docker database atau deployment kubernetes sudah menerapkan konsep *on restart* padahal by default docker dan kubernetes tidak menerapkan ini (jika server dimatikan lalu dinyalakan ulang service tetap mati dan harus dinyalakan ulang). Jelaskan dibagian mana sistem *start up* ini bekerja dan apa yang sebenarnya diterapkannya?

**Jawaban :**

- **Docker database** dijalankan dengan `docker compose up -d`. Ketika service Docker pada host hidup kembali, compose akan menjalankan ulang container yang sebelumnya berstatus running sehingga PostgreSQL langsung tersedia lagi. Selain itu volume `insurance-db` menyimpan state sehingga container baru tidak perlu re-initialize data.
- **Kubernetes deployment** menerapkan konsep start-up lewat controller `Deployment`. Setelah EC2 (k3s) reboot, service `k3s` (systemd) bangkit otomatis dan scheduler membaca desired state (`replicas: 1`). Jika Pod belum ada, controller membuat Pod baru dan kubelet menjalankannya hingga lulus readiness probe — inilah mekanisme self-healing yang membuat aplikasi start otomatis.

#### 9. Apa keuntungan dari menerapkan kubernetes pada proses deployment kalian, dibandingkan langsung run image docker saja di server?

- Deklaratif: cukup `kubectl apply` manifest dan Kubernetes menjaga state sesuai spesifikasi (replikasi, rollout, rollback).
- Skalabilitas horizontal dan isolasi namespace; cukup ubah `replicas` atau namespace tanpa menyentuh host-level service.
- Integrasi dengan Ingress (Traefik) memungkinkan banyak layanan berbagi Elastic IP dengan host-based routing dan TLS.
- Self-healing & observability: ketika container crash, controller otomatis membuat pengganti dan kita bisa memantau via `kubectl describe`/`logs`.

#### 10. Jelaskan perbedaan antara ketiga tipe service dari kubernetes, yaitu ClusterIP, NodePort dan LoadBalancer? Dan kira-kira mengapa menggunakan ClusterIP merupakan pilihan yang sesuai untuk praktikum ini?

**Jawaban :**

- **ClusterIP** – hanya dapat diakses dari dalam klaster; memberi virtual IP stabil untuk antar-Pod atau Ingress.
- **NodePort** – membuka port tinggi (30000-32767) di setiap node agar dapat diakses dari luar; tidak fleksibel untuk banyak layanan dan perlu firewall manual.
- **LoadBalancer** – meminta load balancer eksternal dari cloud provider dan memberikan IP publik dedicated (biasanya berbayar).
- Praktikum ini sudah memiliki Traefik sebagai ingress yang menghadap publik. Ia membutuhkan backend berupa ClusterIP, sehingga opsi ini paling sederhana dan aman; NodePort/LoadBalancer akan menambah attack surface tanpa manfaat tambahan.

#### 11. Apa pelajaran terpenting yang kamu dapatkan dari proses deployment otomatis ini, dan bagaimana konsep CI/CD bisa diterapkan pada proyek lain?

**Jawaban :**

- Hal terpenting adalah konsistensi pipeline: setiap push melewati jalur build → containerize → deploy sehingga aplikasi selalu siap rilis dan regresi cepat diketahui.
- Konsep CI/CD dapat direplikasi ke proyek lain dengan menukar toolchain (mis. Maven atau Python), menambahkan pengecekan tambahan (lint, test, scan), serta menerapkan multi-environment (dev/staging/prod). Prinsipnya tetap sama: deklarasikan tahap otomatis, gunakan secret terpisah, dan awasi hasilnya lewat observability.