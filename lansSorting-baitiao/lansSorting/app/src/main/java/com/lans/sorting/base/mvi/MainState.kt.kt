package com.lans.sorting.base.mvi

interface MainState


class LoadingState(val show:Boolean) : MainState
class InitState : MainState
class FinishActivityState : MainState
class LoadErrorState(val error: String) : MainState
class LoadSuccsState<T>(val data: List<T>?) : MainState
class LoadSuccState<T>(val data: T?) : MainState

