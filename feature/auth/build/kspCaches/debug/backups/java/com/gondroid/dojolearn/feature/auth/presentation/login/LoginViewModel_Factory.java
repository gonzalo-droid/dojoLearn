package com.gondroid.dojolearn.feature.auth.presentation.login;

import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginMockUseCase;
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithEmailUseCase;
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithFacebookUseCase;
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithGoogleUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class LoginViewModel_Factory implements Factory<LoginViewModel> {
  private final Provider<LoginWithEmailUseCase> loginWithEmailUseCaseProvider;

  private final Provider<LoginWithGoogleUseCase> loginWithGoogleUseCaseProvider;

  private final Provider<LoginWithFacebookUseCase> loginWithFacebookUseCaseProvider;

  private final Provider<LoginMockUseCase> loginMockUseCaseProvider;

  public LoginViewModel_Factory(Provider<LoginWithEmailUseCase> loginWithEmailUseCaseProvider,
      Provider<LoginWithGoogleUseCase> loginWithGoogleUseCaseProvider,
      Provider<LoginWithFacebookUseCase> loginWithFacebookUseCaseProvider,
      Provider<LoginMockUseCase> loginMockUseCaseProvider) {
    this.loginWithEmailUseCaseProvider = loginWithEmailUseCaseProvider;
    this.loginWithGoogleUseCaseProvider = loginWithGoogleUseCaseProvider;
    this.loginWithFacebookUseCaseProvider = loginWithFacebookUseCaseProvider;
    this.loginMockUseCaseProvider = loginMockUseCaseProvider;
  }

  @Override
  public LoginViewModel get() {
    return newInstance(loginWithEmailUseCaseProvider.get(), loginWithGoogleUseCaseProvider.get(), loginWithFacebookUseCaseProvider.get(), loginMockUseCaseProvider.get());
  }

  public static LoginViewModel_Factory create(
      Provider<LoginWithEmailUseCase> loginWithEmailUseCaseProvider,
      Provider<LoginWithGoogleUseCase> loginWithGoogleUseCaseProvider,
      Provider<LoginWithFacebookUseCase> loginWithFacebookUseCaseProvider,
      Provider<LoginMockUseCase> loginMockUseCaseProvider) {
    return new LoginViewModel_Factory(loginWithEmailUseCaseProvider, loginWithGoogleUseCaseProvider, loginWithFacebookUseCaseProvider, loginMockUseCaseProvider);
  }

  public static LoginViewModel newInstance(LoginWithEmailUseCase loginWithEmailUseCase,
      LoginWithGoogleUseCase loginWithGoogleUseCase,
      LoginWithFacebookUseCase loginWithFacebookUseCase, LoginMockUseCase loginMockUseCase) {
    return new LoginViewModel(loginWithEmailUseCase, loginWithGoogleUseCase, loginWithFacebookUseCase, loginMockUseCase);
  }
}
