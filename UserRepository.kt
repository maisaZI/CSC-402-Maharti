package edu.iau.cshj.csc402.demo.repository

import edu.iau.cshj.csc402.demo.data.UserDao
import edu.iau.cshj.csc402.demo.data.UserEntity

class UserRepository(
    private val userDao: UserDao
) {

    suspend fun getById(userID: Int): UserEntity? {
        return userDao.getById(userID)
    }

    suspend fun getByEmail(email: String): UserEntity? {
        return userDao.getByEmail(email)
    }

    suspend fun insert(user: UserEntity) {
        userDao.insert(user)
    }

    suspend fun update(user: UserEntity) {
        userDao.update(user)
    }

    suspend fun updatePassword(userID: Int, passwordHash: String) {
        userDao.updatePassword(userID, passwordHash)
    }
}
