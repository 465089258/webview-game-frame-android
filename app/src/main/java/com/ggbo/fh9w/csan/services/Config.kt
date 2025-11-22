package com.ggbo.fh9w.csan.services

import com.ggbo.fh9w.csan.MainActivity

class Config(private val activity: MainActivity) : BaseService(), OptionService {
    override suspend fun get(params: Map<String, Any>): Any? {
        return null
    }

    override suspend fun doInit(params: Map<String, Any>) {

    }
}