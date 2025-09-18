import { createStore } from 'vuex'

export default createStore({
  state: {
    user: null,
    token: null
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
    },
    SET_TOKEN(state, token) {
      state.token = token
    }
  },
  actions: {
    login({ commit }) {
      // 登录逻辑
      return new Promise((resolve) => {
        // 这里应该调用API进行登录
        // 为了演示，我们直接设置token
        commit('SET_TOKEN', 'mock-token')
        commit('SET_USER', { name: 'admin' })
        resolve()
      })
    },
    logout({ commit }) {
      commit('SET_TOKEN', null)
      commit('SET_USER', null)
    }
  },
  getters: {
    isAuthenticated: state => !!state.token
  }
})