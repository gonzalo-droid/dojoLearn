# Fake Data & Mock Strategy — LMS Android App

## Estrategia: OkHttp MockInterceptor

En lugar de mockear cada Repository, interceptamos a nivel de OkHttp.
Esto permite validar **todo el flujo real** (Retrofit → OkHttp → JSON parsing → Repository → UseCase → ViewModel) sin backend.

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────────┐
│  ViewModel   │ ──▶ │  Repository Impl  │ ──▶ │  Retrofit/API   │
└─────────────┘     └──────────────────┘     └────────┬────────┘
                                                       │
                                              ┌────────▼────────┐
                                              │    OkHttp Client │
                                              └────────┬────────┘
                                                       │
                                           ┌───────────▼───────────┐
                                           │  MockInterceptor      │
                                           │  (solo en debug)      │
                                           │  Lee JSON de assets/  │
                                           └───────────────────────┘
```

---

## Estructura de archivos mock

```
app/src/debug/
  └── java/.../mock/
        └── MockInterceptor.kt

app/src/main/assets/mock/
  ├── auth_login.json
  ├── auth_login_google.json
  ├── auth_forgot_password.json
  ├── profile_me.json
  ├── profile_update.json
  ├── subscriptions_in_progress.json
  ├── subscriptions_finished.json
  ├── subscriptions_packages.json
  ├── learning_package_detail.json
  ├── courses_advances.json
  ├── topics_preview.json
  ├── my_files.json
  ├── check_available_files.json
  ├── my_certificates.json
  ├── download_file.json
  ├── conversations.json
  ├── conversations_support.json
  ├── messages.json
  ├── messages_participants.json
  ├── payments.json
  └── users_by_course.json
```

---

## 1. MockInterceptor.kt

```kotlin
package com.lmsapp.mock

import android.content.Context
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockInterceptor(
    private val context: Context
) : Interceptor {

    private val mockMap = mapOf(
        // Auth
        "POST:/auth/login" to "mock/auth_login.json",
        "POST:/auth/login-google" to "mock/auth_login_google.json",
        "POST:/auth/login-facebook" to "mock/auth_login_google.json", // same structure
        "POST:/auth/forgot-password" to "mock/auth_forgot_password.json",

        // Profile
        "GET:/profile" to "mock/profile_me.json",
        "POST:/self-update" to "mock/profile_update.json",

        // Subscriptions (in progress)
        "GET:/subscriptions?is_finished=false&classification=course&not_in_learning_package=true" 
            to "mock/subscriptions_in_progress.json",
        // Subscriptions (finished)
        "GET:/subscriptions?is_finished=true&classification=course&not_in_learning_package=true" 
            to "mock/subscriptions_finished.json",
        // Subscriptions (packages)
        "GET:/subscriptions?classification=learning_package" 
            to "mock/subscriptions_packages.json",

        // Course advances
        "POST:/courses-advances" to "mock/courses_advances.json",

        // Topics
        "GET:/topics_preview/" to "mock/topics_preview.json",

        // Files
        "GET:/my-files/" to "mock/my_files.json",
        "GET:/check-available-files/" to "mock/check_available_files.json",

        // Certificates
        "POST:/my-certificates/" to "mock/my_certificates.json",

        // Download
        "GET:/download-file/" to "mock/download_file.json",

        // Conversations
        "GET:/conversations?to_support=false" to "mock/conversations.json",
        "GET:/conversations?to_support=true" to "mock/conversations_support.json",
        "GET:/messages/" to "mock/messages.json",
        "GET:/messages-participants" to "mock/messages_participants.json",

        // Payments
        "GET:/payments" to "mock/payments.json",

        // Users
        "GET:/users" to "mock/users_by_course.json",
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val method = request.method
        val path = request.url.encodedPath
        val query = request.url.query

        // Buscar match exacto primero, luego por prefijo
        val key = findMockKey(method, path, query)
            ?: return chain.proceed(request) // No mock → request real

        val jsonFileName = mockMap[key] ?: return chain.proceed(request)
        val json = context.assets.open(jsonFileName).bufferedReader().readText()

        return Response.Builder()
            .code(200)
            .message("Mock response")
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }

    private fun findMockKey(method: String, path: String, query: String?): String? {
        val fullKey = if (query != null) "$method:$path?$query" else "$method:$path"

        // Exact match
        mockMap[fullKey]?.let { return fullKey }

        // Prefix match (para paths con IDs dinámicos como /topics_preview/123)
        return mockMap.keys.firstOrNull { key ->
            val keyMethod = key.substringBefore(":")
            val keyPath = key.substringAfter(":").substringBefore("?")
            method == keyMethod && path.startsWith(keyPath)
        }
    }
}
```

---

## 2. Hilt Module para inyectar el MockInterceptor

```kotlin
// Solo en src/debug/
@Module
@InstallIn(SingletonComponent::class)
object MockNetworkModule {

    @Provides
    @Singleton
    @Named("mock")
    fun provideMockInterceptor(
        @ApplicationContext context: Context
    ): Interceptor = MockInterceptor(context)
}

// En el NetworkModule principal, condicionalmente:
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        @Named("mock") mockInterceptor: Interceptor? = null // null en release
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .apply {
                if (BuildConfig.DEBUG && mockInterceptor != null) {
                    addInterceptor(mockInterceptor)
                }
                addInterceptor(authInterceptor)
            }
            .build()
    }
}
```

---

## 3. Archivos JSON — Fake Data

### auth_login.json
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyX2lkIjoxMDEsImVtYWlsIjoiZ29uemFsby50ZXN0QGxtcy5jb20iLCJyb2xlIjoic3R1ZGVudCIsImlhdCI6MTcxNjAwMDAwMH0.fake_signature_for_testing",
    "expired_at": "2026-07-16T23:59:59.000Z"
  },
  "message": "Login exitoso"
}
```

### auth_login_google.json
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyX2lkIjoxMDEsInByb3ZpZGVyIjoiZ29vZ2xlIiwiaWF0IjoxNzE2MDAwMDAwfQ.fake_google_signature",
    "expired_at": "2026-07-16T23:59:59.000Z"
  },
  "message": "Login con Google exitoso"
}
```

### auth_forgot_password.json
```json
{
  "success": true,
  "data": null,
  "message": "Se ha enviado un enlace de recuperación a tu correo electrónico"
}
```

### profile_me.json
```json
{
  "success": true,
  "data": {
    "id": 101,
    "first_name": "Carlos",
    "last_name": "Mendoza",
    "second_last_name": "Rivera",
    "name": "Carlos Mendoza Rivera",
    "email": "carlos.mendoza@test.com",
    "phone": "987654321",
    "phone_code": "+51",
    "document_type": "DNI",
    "document_number": "72345678",
    "gender": "male",
    "date_of_birth": "1995-03-15",
    "address": "Av. Javier Prado 1234, San Isidro",
    "country_id": 173,
    "country": {
      "id": 173,
      "name": "Perú",
      "code": "PE"
    },
    "avatar": "https://picsum.photos/id/64/200/200",
    "role": "student",
    "plan": {
      "id": 2,
      "name": "Pro",
      "slug": "pro",
      "features": ["quizzes", "forums", "certificates"]
    },
    "permissions": ["view_courses", "take_quizzes", "view_forums", "download_certificates"],
    "suspended_at": null
  }
}
```

### profile_update.json
```json
{
  "success": true,
  "data": {
    "id": 101,
    "first_name": "Carlos",
    "last_name": "Mendoza",
    "second_last_name": "Rivera",
    "name": "Carlos Mendoza Rivera",
    "email": "carlos.mendoza@test.com",
    "phone": "999888777",
    "phone_code": "+51",
    "document_type": "DNI",
    "document_number": "72345678",
    "gender": "male",
    "date_of_birth": "1995-03-15",
    "address": "Av. Javier Prado 1234, San Isidro",
    "country_id": 173,
    "avatar": "https://picsum.photos/id/64/200/200",
    "role": "student",
    "plan": null,
    "permissions": [],
    "suspended_at": null
  },
  "message": "Perfil actualizado correctamente"
}
```

### subscriptions_in_progress.json
```json
{
  "success": true,
  "data": [
    {
      "id": 501,
      "user_id": 101,
      "course_id": 10,
      "group_id": 1,
      "status": "active",
      "type": "subscription",
      "classification": "course",
      "is_finished": false,
      "has_certificate": false,
      "has_degree": false,
      "has_record": false,
      "purchased_certificate": false,
      "purchased_record": false,
      "amount": 0,
      "time_session": 3600,
      "rating": null,
      "registered_at": "2026-01-15T10:00:00.000Z",
      "registered_by": 1,
      "last_connection_at": "2026-04-14T18:30:00.000Z",
      "billing": null,
      "billing_id": null,
      "next_payment_date": null,
      "suspended_at": null,
      "suspended_by": null,
      "suspended_reason": null,
      "learning_package_id": null,
      "learning_package": null,
      "course": {
        "id": 10,
        "title": "Desarrollo Android con Kotlin",
        "description_short": "Aprende a crear apps Android profesionales usando Kotlin y Jetpack Compose",
        "description_large": "<p>Curso completo de desarrollo Android moderno. Cubrimos desde los fundamentos de Kotlin hasta arquitecturas avanzadas con Clean Architecture, Hilt, y Jetpack Compose.</p><p>Incluye proyectos prácticos y casos reales de la industria.</p>",
        "code": "AND-101",
        "slug": "desarrollo-android-kotlin",
        "main_image": {
          "id": 1,
          "url": "https://picsum.photos/id/0/800/400",
          "thumbnail": "https://picsum.photos/id/0/400/200"
        },
        "secondary_images": [],
        "category_id": 3,
        "category": {
          "id": 3,
          "name": "Tecnología",
          "slug": "tecnologia"
        },
        "groups": [
          {
            "id": 1,
            "name": "Grupo A - Marzo 2026",
            "start_date": "2026-03-01",
            "end_date": "2026-06-30",
            "teachers": [
              {
                "id": 50,
                "name": "Ana García López",
                "avatar": "https://picsum.photos/id/65/100/100",
                "role": "teacher"
              }
            ]
          }
        ],
        "lessons_count": 24,
        "students_count": 156,
        "duration": "4 meses",
        "modality": "virtual",
        "methodology": "Clases en vivo + material asíncrono",
        "nature": "paid",
        "origin": "platform",
        "language_id": 1,
        "certificate": true,
        "record": true,
        "is_free": false,
        "is_shop": true,
        "is_purchased": true,
        "amount": 299,
        "currency": "USD",
        "discount": null,
        "coupon": null,
        "coupon_id": null,
        "benefits": "<ul><li>Acceso de por vida al material</li><li>Certificado digital</li><li>Soporte en foros</li></ul>",
        "target": "Desarrolladores junior y mid-level que quieran especializarse en Android",
        "instructions": "Necesitas Android Studio instalado y conocimientos básicos de programación",
        "syllabus_link": "https://example.com/syllabus/and-101.pdf",
        "presentation_link": "https://example.com/presentations/and-101.pdf",
        "schedule_link": null,
        "politics_link": "https://example.com/politics",
        "external_id": "",
        "external_link": null,
        "rating_average": 4,
        "rating_count": 89,
        "self_study_hour": 40,
        "synchronous_hour": "24",
        "asynchronous_hour": "16",
        "suspended_at": null
      },
      "group": {
        "id": 1,
        "name": "Grupo A - Marzo 2026",
        "start_date": "2026-03-01",
        "end_date": "2026-06-30"
      },
      "user": null
    },
    {
      "id": 502,
      "user_id": 101,
      "course_id": 20,
      "group_id": 2,
      "status": "active",
      "type": "subscription",
      "classification": "course",
      "is_finished": false,
      "has_certificate": false,
      "has_degree": false,
      "has_record": false,
      "purchased_certificate": false,
      "purchased_record": false,
      "amount": 0,
      "time_session": 1800,
      "rating": null,
      "registered_at": "2026-02-01T10:00:00.000Z",
      "registered_by": 1,
      "last_connection_at": "2026-04-10T20:15:00.000Z",
      "billing": null,
      "billing_id": null,
      "next_payment_date": null,
      "suspended_at": null,
      "suspended_by": null,
      "suspended_reason": null,
      "learning_package_id": null,
      "learning_package": null,
      "course": {
        "id": 20,
        "title": "UX/UI Design Fundamentals",
        "description_short": "Domina los principios de diseño de experiencia e interfaz de usuario",
        "description_large": "<p>Aprende a diseñar interfaces intuitivas y atractivas. Desde wireframes hasta prototipos interactivos con Figma.</p>",
        "code": "UX-201",
        "slug": "ux-ui-design-fundamentals",
        "main_image": {
          "id": 2,
          "url": "https://picsum.photos/id/3/800/400",
          "thumbnail": "https://picsum.photos/id/3/400/200"
        },
        "secondary_images": [],
        "category_id": 5,
        "category": {
          "id": 5,
          "name": "Diseño",
          "slug": "diseno"
        },
        "groups": [
          {
            "id": 2,
            "name": "Grupo B - Feb 2026",
            "start_date": "2026-02-15",
            "end_date": "2026-05-15",
            "teachers": [
              {
                "id": 51,
                "name": "Miguel Torres Ruiz",
                "avatar": "https://picsum.photos/id/66/100/100",
                "role": "teacher"
              }
            ]
          }
        ],
        "lessons_count": 18,
        "students_count": 210,
        "duration": "3 meses",
        "modality": "virtual",
        "methodology": "Talleres prácticos + teoría",
        "nature": "paid",
        "origin": "platform",
        "language_id": 1,
        "certificate": true,
        "record": false,
        "is_free": false,
        "is_shop": true,
        "is_purchased": true,
        "amount": 199,
        "currency": "USD",
        "discount": null,
        "coupon": null,
        "coupon_id": null,
        "benefits": "<ul><li>Plantillas de Figma incluidas</li><li>Portfolio review</li></ul>",
        "target": "Diseñadores y developers que quieran mejorar sus habilidades de UI/UX",
        "instructions": "Cuenta gratuita de Figma requerida",
        "syllabus_link": null,
        "presentation_link": null,
        "schedule_link": null,
        "politics_link": null,
        "external_id": "",
        "external_link": null,
        "rating_average": 5,
        "rating_count": 145,
        "self_study_hour": 30,
        "synchronous_hour": "18",
        "asynchronous_hour": "12",
        "suspended_at": null
      },
      "group": {
        "id": 2,
        "name": "Grupo B - Feb 2026"
      },
      "user": null
    },
    {
      "id": 503,
      "user_id": 101,
      "course_id": 30,
      "group_id": 3,
      "status": "active",
      "type": "subscription",
      "classification": "course",
      "is_finished": false,
      "has_certificate": false,
      "has_degree": false,
      "has_record": false,
      "purchased_certificate": false,
      "purchased_record": false,
      "amount": 0,
      "time_session": 900,
      "rating": null,
      "registered_at": "2026-03-10T10:00:00.000Z",
      "registered_by": 1,
      "last_connection_at": "2026-04-12T14:00:00.000Z",
      "billing": null,
      "billing_id": null,
      "next_payment_date": null,
      "suspended_at": null,
      "suspended_by": null,
      "suspended_reason": null,
      "learning_package_id": null,
      "learning_package": null,
      "course": {
        "id": 30,
        "title": "Data Science con Python",
        "description_short": "Análisis de datos, machine learning y visualización con Python",
        "description_large": "<p>Curso intensivo de ciencia de datos. Pandas, NumPy, Scikit-learn, y visualización con Matplotlib y Seaborn.</p>",
        "code": "DS-301",
        "slug": "data-science-python",
        "main_image": {
          "id": 3,
          "url": "https://picsum.photos/id/7/800/400",
          "thumbnail": "https://picsum.photos/id/7/400/200"
        },
        "secondary_images": [],
        "category_id": 3,
        "category": {
          "id": 3,
          "name": "Tecnología",
          "slug": "tecnologia"
        },
        "groups": [
          {
            "id": 3,
            "name": "Grupo C - Marzo 2026",
            "start_date": "2026-03-10",
            "end_date": "2026-07-10",
            "teachers": [
              {
                "id": 52,
                "name": "Laura Castillo Vega",
                "avatar": "https://picsum.photos/id/67/100/100",
                "role": "teacher"
              }
            ]
          }
        ],
        "lessons_count": 30,
        "students_count": 98,
        "duration": "4 meses",
        "modality": "virtual",
        "methodology": "Notebooks interactivos + proyectos",
        "nature": "paid",
        "origin": "platform",
        "language_id": 1,
        "certificate": true,
        "record": true,
        "is_free": false,
        "is_shop": true,
        "is_purchased": true,
        "amount": 349,
        "currency": "USD",
        "discount": null,
        "coupon": null,
        "coupon_id": null,
        "benefits": "",
        "target": "Profesionales que buscan transicionar a roles de data",
        "instructions": "Python básico requerido",
        "syllabus_link": null,
        "presentation_link": null,
        "schedule_link": null,
        "politics_link": null,
        "external_id": "",
        "external_link": null,
        "rating_average": 4,
        "rating_count": 67,
        "self_study_hour": 50,
        "synchronous_hour": "30",
        "asynchronous_hour": "20",
        "suspended_at": null
      },
      "group": {
        "id": 3,
        "name": "Grupo C - Marzo 2026"
      },
      "user": null
    }
  ],
  "meta": {
    "current_page": 1,
    "last_page": 1,
    "per_page": 10,
    "total": 3
  }
}
```

### subscriptions_finished.json
```json
{
  "success": true,
  "data": [
    {
      "id": 490,
      "user_id": 101,
      "course_id": 5,
      "group_id": 10,
      "status": "active",
      "type": "subscription",
      "classification": "course",
      "is_finished": true,
      "has_certificate": true,
      "has_degree": false,
      "has_record": true,
      "purchased_certificate": true,
      "purchased_record": true,
      "amount": 0,
      "time_session": 7200,
      "rating": 5,
      "registered_at": "2025-08-01T10:00:00.000Z",
      "registered_by": 1,
      "last_connection_at": "2025-12-20T16:00:00.000Z",
      "billing": null,
      "billing_id": null,
      "next_payment_date": null,
      "suspended_at": null,
      "suspended_by": null,
      "suspended_reason": null,
      "learning_package_id": null,
      "learning_package": null,
      "course": {
        "id": 5,
        "title": "Fundamentos de Kotlin",
        "description_short": "Aprende Kotlin desde cero hasta nivel intermedio",
        "description_large": "<p>Curso base de Kotlin para Android developers.</p>",
        "code": "KT-100",
        "slug": "fundamentos-kotlin",
        "main_image": {
          "id": 5,
          "url": "https://picsum.photos/id/10/800/400",
          "thumbnail": "https://picsum.photos/id/10/400/200"
        },
        "secondary_images": [],
        "category_id": 3,
        "category": { "id": 3, "name": "Tecnología", "slug": "tecnologia" },
        "groups": [],
        "lessons_count": 16,
        "students_count": 320,
        "duration": "2 meses",
        "modality": "virtual",
        "methodology": "Autoaprendizaje + ejercicios",
        "nature": "paid",
        "origin": "platform",
        "language_id": 1,
        "certificate": true,
        "record": true,
        "is_free": false,
        "is_shop": true,
        "is_purchased": true,
        "amount": 149,
        "currency": "USD",
        "discount": null,
        "coupon": null,
        "coupon_id": null,
        "benefits": "",
        "target": "",
        "instructions": "",
        "syllabus_link": null,
        "presentation_link": null,
        "schedule_link": null,
        "politics_link": null,
        "external_id": "",
        "external_link": null,
        "rating_average": 5,
        "rating_count": 250,
        "self_study_hour": 20,
        "synchronous_hour": "0",
        "asynchronous_hour": "16",
        "suspended_at": null
      },
      "group": { "id": 10, "name": "Grupo Agosto 2025" },
      "user": null
    }
  ],
  "meta": {
    "current_page": 1,
    "last_page": 1,
    "per_page": 10,
    "total": 1
  }
}
```

### subscriptions_packages.json
```json
{
  "success": true,
  "data": [
    {
      "id": 600,
      "user_id": 101,
      "course_id": 0,
      "group_id": null,
      "status": "active",
      "type": "subscription",
      "classification": "learning_package",
      "is_finished": false,
      "has_certificate": false,
      "has_degree": false,
      "has_record": false,
      "purchased_certificate": false,
      "purchased_record": false,
      "amount": 0,
      "time_session": 0,
      "rating": null,
      "registered_at": "2026-01-01T10:00:00.000Z",
      "registered_by": 1,
      "last_connection_at": null,
      "billing": null,
      "billing_id": null,
      "next_payment_date": null,
      "suspended_at": null,
      "suspended_by": null,
      "suspended_reason": null,
      "learning_package_id": 1,
      "learning_package": {
        "id": 1,
        "title": "Pack Full-Stack Developer",
        "description": "Paquete completo: Android + Backend + UX",
        "image_url": "https://picsum.photos/id/20/800/400",
        "courses_count": 3,
        "items": [
          { "course_id": 10, "title": "Desarrollo Android con Kotlin", "order": 1 },
          { "course_id": 20, "title": "UX/UI Design Fundamentals", "order": 2 },
          { "course_id": 30, "title": "Data Science con Python", "order": 3 }
        ]
      },
      "course": null,
      "group": null,
      "user": null
    }
  ],
  "meta": {
    "current_page": 1,
    "last_page": 1,
    "per_page": 10,
    "total": 1
  }
}
```

### learning_package_detail.json
```json
{
  "success": true,
  "data": {
    "id": 600,
    "user_id": 101,
    "course_id": 0,
    "status": "active",
    "classification": "learning_package",
    "learning_package_id": 1,
    "learning_package": {
      "id": 1,
      "title": "Pack Full-Stack Developer",
      "description": "Paquete completo para convertirte en developer full-stack",
      "image_url": "https://picsum.photos/id/20/800/400",
      "courses_count": 3
    },
    "learning_package_items": [
      { "course_id": 10, "title": "Desarrollo Android con Kotlin", "order": 1 },
      { "course_id": 20, "title": "UX/UI Design Fundamentals", "order": 2 },
      { "course_id": 30, "title": "Data Science con Python", "order": 3 }
    ],
    "course_ids_by_learning_package": [10, 20, 30]
  }
}
```

### courses_advances.json
```json
{
  "success": true,
  "data": [
    { "course_id": 10, "percentage": "65.5" },
    { "course_id": 20, "percentage": "42.0" },
    { "course_id": 30, "percentage": "18.3" },
    { "course_id": 5, "percentage": "100.0" }
  ]
}
```

### topics_preview.json
```json
{
  "success": true,
  "data": [
    {
      "id": 100,
      "course_id": 10,
      "parent_id": null,
      "title": "Módulo 1: Fundamentos de Kotlin",
      "order": 1,
      "type": "module",
      "children": [
        {
          "id": 101,
          "course_id": 10,
          "parent_id": 100,
          "title": "1.1 Introducción a Kotlin",
          "order": 1,
          "type": "video",
          "children": []
        },
        {
          "id": 102,
          "course_id": 10,
          "parent_id": 100,
          "title": "1.2 Variables y tipos de datos",
          "order": 2,
          "type": "video",
          "children": []
        },
        {
          "id": 103,
          "course_id": 10,
          "parent_id": 100,
          "title": "1.3 Funciones y lambdas",
          "order": 3,
          "type": "html",
          "children": []
        },
        {
          "id": 104,
          "course_id": 10,
          "parent_id": 100,
          "title": "1.4 Material complementario",
          "order": 4,
          "type": "document",
          "children": []
        }
      ]
    },
    {
      "id": 200,
      "course_id": 10,
      "parent_id": null,
      "title": "Módulo 2: Android Basics",
      "order": 2,
      "type": "module",
      "children": [
        {
          "id": 201,
          "course_id": 10,
          "parent_id": 200,
          "title": "2.1 Configuración del entorno",
          "order": 1,
          "type": "video",
          "children": []
        },
        {
          "id": 202,
          "course_id": 10,
          "parent_id": 200,
          "title": "2.2 Activities y Fragments",
          "order": 2,
          "type": "video",
          "children": []
        },
        {
          "id": 203,
          "course_id": 10,
          "parent_id": 200,
          "title": "2.3 Jetpack Compose intro",
          "order": 3,
          "type": "html",
          "children": []
        },
        {
          "id": 204,
          "course_id": 10,
          "parent_id": 200,
          "title": "2.4 Layouts y componentes",
          "order": 4,
          "type": "video",
          "children": []
        }
      ]
    },
    {
      "id": 300,
      "course_id": 10,
      "parent_id": null,
      "title": "Módulo 3: Arquitectura",
      "order": 3,
      "type": "module",
      "children": [
        {
          "id": 301,
          "course_id": 10,
          "parent_id": 300,
          "title": "3.1 MVVM y Clean Architecture",
          "order": 1,
          "type": "video",
          "children": []
        },
        {
          "id": 302,
          "course_id": 10,
          "parent_id": 300,
          "title": "3.2 Dependency Injection con Hilt",
          "order": 2,
          "type": "video",
          "children": []
        },
        {
          "id": 303,
          "course_id": 10,
          "parent_id": 300,
          "title": "3.3 Networking con Retrofit",
          "order": 3,
          "type": "html",
          "children": []
        },
        {
          "id": 304,
          "course_id": 10,
          "parent_id": 300,
          "title": "3.4 Persistencia con Room",
          "order": 4,
          "type": "video",
          "children": []
        },
        {
          "id": 305,
          "course_id": 10,
          "parent_id": 300,
          "title": "3.5 Ejercicios del módulo",
          "order": 5,
          "type": "document",
          "children": []
        }
      ]
    }
  ]
}
```

### my_files.json
```json
{
  "success": true,
  "data": [
    {
      "id": 1001,
      "name": "Guía de Kotlin Avanzado",
      "type": "material",
      "code": "MAT-001",
      "hash": "abc123def456",
      "bucket": "materials",
      "course_id": 10,
      "user_id": 101,
      "number": "001",
      "year": 2026,
      "data": {
        "filename": "guia_kotlin_avanzado.pdf",
        "size": "2.4 MB",
        "mime_type": "application/pdf",
        "pages": 45
      }
    },
    {
      "id": 1002,
      "name": "Ejercicios Módulo 1",
      "type": "material",
      "code": "MAT-002",
      "hash": "xyz789ghi012",
      "bucket": "materials",
      "course_id": 10,
      "user_id": 101,
      "number": "002",
      "year": 2026,
      "data": {
        "filename": "ejercicios_modulo_1.pdf",
        "size": "1.1 MB",
        "mime_type": "application/pdf",
        "pages": 20
      }
    },
    {
      "id": 1003,
      "name": "Slides - Clean Architecture",
      "type": "material",
      "code": "MAT-003",
      "hash": "qwe345rty678",
      "bucket": "materials",
      "course_id": 10,
      "user_id": 101,
      "number": "003",
      "year": 2026,
      "data": {
        "filename": "clean_architecture_slides.pptx",
        "size": "5.8 MB",
        "mime_type": "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "pages": 32
      }
    }
  ]
}
```

### check_available_files.json
```json
{
  "success": true,
  "data": {
    "certificate": true,
    "record": false
  }
}
```

### my_certificates.json
```json
{
  "success": true,
  "data": {
    "id": 2001,
    "name": "Certificado - Fundamentos de Kotlin",
    "type": "certificate",
    "code": "CERT-KT100-2025",
    "hash": "cert_hash_abc123",
    "bucket": "certificates",
    "course_id": 5,
    "user_id": 101,
    "number": "CERT-2025-0042",
    "year": 2025,
    "data": {
      "filename": "certificado_fundamentos_kotlin.pdf",
      "size": "850 KB",
      "mime_type": "application/pdf",
      "pages": 1
    }
  }
}
```

### download_file.json
```json
{
  "success": true,
  "data": {
    "file": "base64_content_placeholder",
    "filename": "guia_kotlin_avanzado.pdf",
    "file_url": "https://example-cdn.com/files/guia_kotlin_avanzado.pdf?token=temp_token_abc&expires=1718400000"
  }
}
```

### conversations.json
```json
{
  "success": true,
  "data": [
    {
      "id": 301,
      "uuid": "conv-uuid-001",
      "course_id": 10,
      "is_broadcast": false,
      "can_by_reply": true,
      "reply_to_author": false,
      "to_support": false,
      "createdBy": {
        "id": 50,
        "first_name": "Ana",
        "last_name": "García",
        "second_last_name": "López",
        "name": "Ana García López",
        "email": "ana.garcia@lms.com",
        "avatar": "https://picsum.photos/id/65/100/100",
        "role": "teacher",
        "phone": "",
        "phone_code": "",
        "document_type": "",
        "document_number": "",
        "gender": "",
        "date_of_birth": "",
        "address": ""
      },
      "firstMessage": {
        "id": 4001,
        "uuid": "msg-uuid-001",
        "subject": "Bienvenidos al curso de Android",
        "content": "¡Hola a todos! Les doy la bienvenida al curso de Desarrollo Android con Kotlin. En este espacio pueden hacer preguntas sobre el contenido del curso.",
        "type": "text",
        "classification": "general",
        "status": "sent",
        "published_at": "2026-03-01T10:00:00.000Z",
        "user_ids": [],
        "send_by": {
          "id": 50,
          "name": "Ana García López",
          "avatar": "https://picsum.photos/id/65/100/100",
          "role": "teacher"
        }
      }
    },
    {
      "id": 302,
      "uuid": "conv-uuid-002",
      "course_id": 10,
      "is_broadcast": false,
      "can_by_reply": true,
      "reply_to_author": false,
      "to_support": false,
      "createdBy": {
        "id": 102,
        "first_name": "Pedro",
        "last_name": "Sánchez",
        "second_last_name": "",
        "name": "Pedro Sánchez",
        "email": "pedro@test.com",
        "avatar": null,
        "role": "student",
        "phone": "",
        "phone_code": "",
        "document_type": "",
        "document_number": "",
        "gender": "",
        "date_of_birth": "",
        "address": ""
      },
      "firstMessage": {
        "id": 4010,
        "uuid": "msg-uuid-010",
        "subject": "Duda sobre coroutines",
        "content": "Hola, tengo una duda sobre el uso de viewModelScope.launch vs lifecycleScope.launch. ¿Cuándo debo usar cada uno?",
        "type": "text",
        "classification": "question",
        "status": "sent",
        "published_at": "2026-04-10T14:30:00.000Z",
        "user_ids": [],
        "send_by": {
          "id": 102,
          "name": "Pedro Sánchez",
          "avatar": null,
          "role": "student"
        }
      }
    },
    {
      "id": 303,
      "uuid": "conv-uuid-003",
      "course_id": 10,
      "is_broadcast": true,
      "can_by_reply": false,
      "reply_to_author": true,
      "to_support": false,
      "createdBy": {
        "id": 50,
        "first_name": "Ana",
        "last_name": "García",
        "second_last_name": "López",
        "name": "Ana García López",
        "email": "ana.garcia@lms.com",
        "avatar": "https://picsum.photos/id/65/100/100",
        "role": "teacher",
        "phone": "",
        "phone_code": "",
        "document_type": "",
        "document_number": "",
        "gender": "",
        "date_of_birth": "",
        "address": ""
      },
      "firstMessage": {
        "id": 4020,
        "uuid": "msg-uuid-020",
        "subject": "Aviso: Clase en vivo reprogramada",
        "content": "La clase en vivo del jueves 17 de abril se reprograma para el viernes 18 a las 7pm. Disculpen las molestias.",
        "type": "text",
        "classification": "announcement",
        "status": "sent",
        "published_at": "2026-04-14T09:00:00.000Z",
        "user_ids": [],
        "send_by": {
          "id": 50,
          "name": "Ana García López",
          "avatar": "https://picsum.photos/id/65/100/100",
          "role": "teacher"
        }
      }
    }
  ],
  "meta": {
    "current_page": 1,
    "last_page": 1,
    "per_page": 10,
    "total": 3
  }
}
```

### conversations_support.json
```json
{
  "success": true,
  "data": [
    {
      "id": 400,
      "uuid": "conv-support-001",
      "course_id": null,
      "is_broadcast": false,
      "can_by_reply": true,
      "reply_to_author": false,
      "to_support": true,
      "createdBy": {
        "id": 101,
        "first_name": "Carlos",
        "last_name": "Mendoza",
        "second_last_name": "Rivera",
        "name": "Carlos Mendoza Rivera",
        "email": "carlos.mendoza@test.com",
        "avatar": "https://picsum.photos/id/64/200/200",
        "role": "student",
        "phone": "",
        "phone_code": "",
        "document_type": "",
        "document_number": "",
        "gender": "",
        "date_of_birth": "",
        "address": ""
      },
      "firstMessage": {
        "id": 5001,
        "uuid": "msg-support-001",
        "subject": "Problema con acceso al curso",
        "content": "No puedo acceder al módulo 3 del curso de Android. Me aparece un error 403.",
        "type": "text",
        "classification": "support",
        "status": "sent",
        "published_at": "2026-04-12T11:00:00.000Z",
        "user_ids": [],
        "send_by": {
          "id": 101,
          "name": "Carlos Mendoza Rivera",
          "avatar": "https://picsum.photos/id/64/200/200",
          "role": "student"
        }
      }
    }
  ],
  "meta": {
    "current_page": 1,
    "last_page": 1,
    "per_page": 10,
    "total": 1
  }
}
```

### messages.json
```json
{
  "success": true,
  "data": [
    {
      "id": 4010,
      "uuid": "msg-uuid-010",
      "subject": "Duda sobre coroutines",
      "content": "Hola, tengo una duda sobre el uso de viewModelScope.launch vs lifecycleScope.launch. ¿Cuándo debo usar cada uno?",
      "type": "text",
      "classification": "question",
      "status": "sent",
      "published_at": "2026-04-10T14:30:00.000Z",
      "user_ids": ["101", "50", "102", "103"],
      "send_by": {
        "id": 102,
        "first_name": "Pedro",
        "last_name": "Sánchez",
        "second_last_name": "",
        "name": "Pedro Sánchez",
        "email": "pedro@test.com",
        "avatar": null,
        "role": "student",
        "phone": "",
        "phone_code": "",
        "document_type": "",
        "document_number": "",
        "gender": "",
        "date_of_birth": "",
        "address": ""
      }
    },
    {
      "id": 4011,
      "uuid": "msg-uuid-011",
      "subject": null,
      "content": "Buena pregunta Pedro. viewModelScope está vinculado al ciclo de vida del ViewModel — se cancela cuando el ViewModel se destruye. lifecycleScope está vinculado al lifecycle del Fragment/Activity. En general, usa viewModelScope para operaciones de datos y lifecycleScope para cosas de UI.",
      "type": "text",
      "classification": "answer",
      "status": "sent",
      "published_at": "2026-04-10T15:10:00.000Z",
      "user_ids": ["101", "50", "102", "103"],
      "send_by": {
        "id": 50,
        "first_name": "Ana",
        "last_name": "García",
        "second_last_name": "López",
        "name": "Ana García López",
        "email": "ana.garcia@lms.com",
        "avatar": "https://picsum.photos/id/65/100/100",
        "role": "teacher",
        "phone": "",
        "phone_code": "",
        "document_type": "",
        "document_number": "",
        "gender": "",
        "date_of_birth": "",
        "address": ""
      }
    },
    {
      "id": 4012,
      "uuid": "msg-uuid-012",
      "subject": null,
      "content": "Gracias profesora! Y si uso Compose, ¿hay algún scope específico para composables?",
      "type": "text",
      "classification": "reply",
      "status": "sent",
      "published_at": "2026-04-10T15:25:00.000Z",
      "user_ids": ["101", "50", "102", "103"],
      "send_by": {
        "id": 102,
        "name": "Pedro Sánchez",
        "avatar": null,
        "role": "student"
      }
    },
    {
      "id": 4013,
      "uuid": "msg-uuid-013",
      "subject": null,
      "content": "Sí, en Compose tienes rememberCoroutineScope() que te da un scope vinculado a la composición. Se cancela cuando el composable sale del árbol.",
      "type": "text",
      "classification": "answer",
      "status": "sent",
      "published_at": "2026-04-10T16:00:00.000Z",
      "user_ids": ["101", "50", "102", "103"],
      "send_by": {
        "id": 50,
        "name": "Ana García López",
        "avatar": "https://picsum.photos/id/65/100/100",
        "role": "teacher"
      }
    },
    {
      "id": 4014,
      "uuid": "msg-uuid-014",
      "subject": null,
      "content": "Yo también tenía esa duda. Muy útil la explicación, gracias!",
      "type": "text",
      "classification": "reply",
      "status": "sent",
      "published_at": "2026-04-10T17:30:00.000Z",
      "user_ids": ["101", "50", "102", "103"],
      "send_by": {
        "id": 103,
        "name": "María López Fernández",
        "avatar": "https://picsum.photos/id/68/100/100",
        "role": "student"
      }
    }
  ]
}
```

### messages_participants.json
```json
{
  "success": true,
  "data": [
    {
      "id": 50,
      "first_name": "Ana",
      "last_name": "García",
      "second_last_name": "López",
      "name": "Ana García López",
      "email": "ana.garcia@lms.com",
      "avatar": "https://picsum.photos/id/65/100/100",
      "role": "teacher",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    },
    {
      "id": 101,
      "first_name": "Carlos",
      "last_name": "Mendoza",
      "second_last_name": "Rivera",
      "name": "Carlos Mendoza Rivera",
      "email": "carlos.mendoza@test.com",
      "avatar": "https://picsum.photos/id/64/200/200",
      "role": "student",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    },
    {
      "id": 102,
      "first_name": "Pedro",
      "last_name": "Sánchez",
      "second_last_name": "",
      "name": "Pedro Sánchez",
      "email": "pedro@test.com",
      "avatar": null,
      "role": "student",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    },
    {
      "id": 103,
      "first_name": "María",
      "last_name": "López",
      "second_last_name": "Fernández",
      "name": "María López Fernández",
      "email": "maria@test.com",
      "avatar": "https://picsum.photos/id/68/100/100",
      "role": "student",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    }
  ]
}
```

### payments.json
```json
{
  "success": true,
  "data": [
    {
      "id": 7001,
      "uuid": "pay-uuid-001",
      "payable": 299.00,
      "currency": "USD",
      "status": "completed",
      "is_confirmed": true,
      "confirmed_at": "2026-01-15T12:00:00.000Z",
      "payment_code": "PAY-2026-001",
      "items": [
        {
          "payment_id": 7001,
          "title": "Desarrollo Android con Kotlin",
          "amount": 299.00,
          "payable": 299.00
        }
      ]
    },
    {
      "id": 7002,
      "uuid": "pay-uuid-002",
      "payable": 199.00,
      "currency": "USD",
      "status": "completed",
      "is_confirmed": true,
      "confirmed_at": "2026-02-01T10:30:00.000Z",
      "payment_code": "PAY-2026-002",
      "items": [
        {
          "payment_id": 7002,
          "title": "UX/UI Design Fundamentals",
          "amount": 199.00,
          "payable": 199.00
        }
      ]
    },
    {
      "id": 7003,
      "uuid": "pay-uuid-003",
      "payable": 499.00,
      "currency": "USD",
      "status": "completed",
      "is_confirmed": true,
      "confirmed_at": "2026-01-01T09:00:00.000Z",
      "payment_code": "PAY-2026-003",
      "items": [
        {
          "payment_id": 7003,
          "title": "Pack Full-Stack Developer",
          "amount": 599.00,
          "payable": 499.00
        }
      ]
    },
    {
      "id": 7004,
      "uuid": "pay-uuid-004",
      "payable": 349.00,
      "currency": "USD",
      "status": "pending",
      "is_confirmed": false,
      "confirmed_at": null,
      "payment_code": "PAY-2026-004",
      "items": [
        {
          "payment_id": 7004,
          "title": "Data Science con Python",
          "amount": 349.00,
          "payable": 349.00
        }
      ]
    }
  ],
  "meta": {
    "current_page": 1,
    "last_page": 1,
    "per_page": 50,
    "total": 4
  }
}
```

### users_by_course.json
```json
{
  "success": true,
  "data": [
    {
      "id": 101,
      "first_name": "Carlos",
      "last_name": "Mendoza",
      "second_last_name": "Rivera",
      "name": "Carlos Mendoza Rivera",
      "email": "carlos.mendoza@test.com",
      "avatar": "https://picsum.photos/id/64/200/200",
      "role": "student",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    },
    {
      "id": 102,
      "first_name": "Pedro",
      "last_name": "Sánchez",
      "second_last_name": "",
      "name": "Pedro Sánchez",
      "email": "pedro@test.com",
      "avatar": null,
      "role": "student",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    },
    {
      "id": 103,
      "first_name": "María",
      "last_name": "López",
      "second_last_name": "Fernández",
      "name": "María López Fernández",
      "email": "maria@test.com",
      "avatar": "https://picsum.photos/id/68/100/100",
      "role": "student",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    },
    {
      "id": 50,
      "first_name": "Ana",
      "last_name": "García",
      "second_last_name": "López",
      "name": "Ana García López",
      "email": "ana.garcia@lms.com",
      "avatar": "https://picsum.photos/id/65/100/100",
      "role": "teacher",
      "phone": "",
      "phone_code": "",
      "document_type": "",
      "document_number": "",
      "gender": "",
      "date_of_birth": "",
      "address": ""
    }
  ]
}
```

---

## 4. BaseResponse wrapper

El backend usa un wrapper consistente. Definirlo así:

```kotlin
data class BaseResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: T?,
    @SerializedName("message") val message: String? = null,
    @SerializedName("meta") val meta: MetaResponse? = null
)

data class MetaResponse(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("last_page") val lastPage: Int,
    @SerializedName("per_page") val perPage: Int,
    @SerializedName("total") val total: Int
)
```

---

## 5. Resumen de IDs para relaciones cruzadas

| Entidad | ID | Relación |
|---------|-----|----------|
| User (estudiante) | 101 | Carlos Mendoza - protagonista |
| User (teacher) | 50 | Ana García López |
| User (student 2) | 102 | Pedro Sánchez |
| User (student 3) | 103 | María López |
| Course Android | 10 | subscription 501, group 1 |
| Course UX/UI | 20 | subscription 502, group 2 |
| Course Data Science | 30 | subscription 503, group 3 |
| Course Kotlin (finished) | 5 | subscription 490, group 10 |
| Learning Package | 1 | subscription 600, cursos [10,20,30] |
| Conversation (bienvenida) | 301 | course 10, by teacher 50 |
| Conversation (duda) | 302 | course 10, by student 102 |
| Conversation (anuncio) | 303 | course 10, broadcast |
| Conversation (soporte) | 400 | by student 101 |

Todos los IDs son consistentes entre archivos para que las relaciones funcionen correctamente en la app.